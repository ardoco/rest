/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.service;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.ReentrantLock;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.kit.kastel.mcse.ardoco.llm.util.EnvironmentProvider;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.ArDoCoApiResult;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.LissaTraceLink;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.TraceLinkType;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.exception.ArdocoException;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa.LissaConfigurationPreset;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa.LissaEvaluationConfigurationFactory;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.repository.CurrentlyRunningRequestsRepository;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.repository.DatabaseAccessor;
import edu.kit.kastel.sdq.lissa.ratlr.Evaluation;
import edu.kit.kastel.sdq.lissa.ratlr.configuration.EvaluationConfiguration;
import edu.kit.kastel.sdq.lissa.ratlr.knowledge.Artifact.ArtifactType;
import edu.kit.kastel.sdq.lissa.ratlr.knowledge.TraceLink;

@Service("LissaService")
public class LissaService extends AbstractService {

    private static final Logger logger = LoggerFactory.getLogger(LissaService.class);
    private static final String ERROR_PREFIX = "Error: ";

    // Serializes all LiSSA evaluation runs process-wide, since LiSSA's CacheManager is a static
    // singleton pointed at each run's own cache dir, and result files go to the shared working dir.
    private static final ReentrantLock EXECUTION_LOCK = new ReentrantLock();
    private static final String LISSA_OUTPUT_GLOB = "{results,traceLinks}-in_memory_configuration.json_*.{md,csv}";

    @Autowired
    private CurrentlyRunningRequestsRepository currentlyRunningRequestsRepository;

    @Autowired
    private DatabaseAccessor databaseAccessor;

    @Autowired
    private LissaEvaluationConfigurationFactory configFactory;

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Starts a LiSSA run unless its result is already known or being computed. A stored failure does not count as a
     * known result: LiSSA calls external LLM providers, so failures can be transient or caused by credentials, which
     * are not part of the ID. The failure stays retrievable until a retry overwrites it.
     *
     * @param uploadDir   directory containing the uploaded source and target files. This service takes ownership and
     *                    deletes it once it is no longer needed, whether or not a run is started.
     * @param environment the environment to run LiSSA with
     */
    public Optional<ArDoCoApiResult> runPipeline(List<File> sourceFiles, ArtifactType sourceType, List<File> targetFiles, ArtifactType targetType,
            Path uploadDir, String id, LissaConfigurationPreset preset, @Nullable String additionalConfigsJson, EnvironmentProvider environment) {
        boolean started = false;
        try {
            if (resultIsOnItsWay(id)) {
                return Optional.empty();
            }
            if (resultIsInDatabase(id) && !previousRunFailed(id)) {
                return Optional.of(getResultFromDatabase(id));
            }
            logger.info("Start new TLR of type {} for {}", TraceLinkType.LISSA, id);
            CompletableFuture<ArDoCoApiResult> future = CompletableFuture.supplyAsync(() -> runPipelineAsync(sourceFiles, sourceType, targetFiles, targetType,
                    uploadDir, id, preset, additionalConfigsJson, environment));
            started = true;
            currentlyRunningRequestsRepository.addRequest(id, future);
            return Optional.empty();
        } finally {
            if (!started) {
                deleteQuietly(uploadDir);
            }
        }
    }

    private boolean previousRunFailed(String id) {
        String stored = databaseAccessor.getResult(id);
        return stored == null || stored.startsWith(ERROR_PREFIX);
    }

    private ArDoCoApiResult runPipelineAsync(List<File> sourceFiles, ArtifactType sourceType, List<File> targetFiles, ArtifactType targetType, Path uploadDir,
            String id, LissaConfigurationPreset preset, @Nullable String additionalConfigsJson, EnvironmentProvider environment) {
        ArDoCoApiResult traceLinkJson;
        Path workingDir = null;
        try {
            workingDir = Files.createTempDirectory("lissa-" + id);
            EvaluationConfiguration config = configFactory.build(sourceFiles, sourceType, targetFiles, targetType, workingDir, preset, additionalConfigsJson);
            logger.info("Using the following config: {}", config);

            Set<TraceLink> traceLinks;
            EXECUTION_LOCK.lock();
            try {
                logger.info("Running LiSSA evaluation in-process...");
                traceLinks = new Evaluation(config, environment).run();
            } finally {
                deleteLissaOutputFiles();
                EXECUTION_LOCK.unlock();
            }
            logger.info("LiSSA evaluation results: {}", traceLinks);
            List<LissaTraceLink> mapped = traceLinks.stream().map(tl -> new LissaTraceLink(tl.sourceId(), tl.targetId())).toList();
            traceLinkJson = new ArDoCoApiResult(mapper.writeValueAsString(mapped));
            databaseAccessor.saveResult(id, traceLinkJson.buildJsonString());

        } catch (Exception e) {
            String message = String.format("Error occurred while running LiSSA asynchronously for ID %s : %s", id, e.getMessage());
            logger.error(message, e);
            databaseAccessor.saveResult(id, ERROR_PREFIX + message);
            throw new ArdocoException(message, e);
        } finally {
            currentlyRunningRequestsRepository.removeRequest(id);
            deleteQuietly(uploadDir);
            deleteQuietly(workingDir);
        }
        return traceLinkJson;
    }

    /**
     * LiSSA always writes its statistics report and a trace link CSV into the current working directory. We only need
     * the returned trace links, so remove those files. Must be called while holding {@link #EXECUTION_LOCK}.
     */
    private void deleteLissaOutputFiles() {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(Path.of("").toAbsolutePath(), LISSA_OUTPUT_GLOB)) {
            for (Path file : files) {
                Files.deleteIfExists(file);
            }
        } catch (Exception e) {
            logger.warn("Failed to clean up LiSSA output files: {}", e.getMessage());
        }
    }

    /**
     * Recursively deletes the given directory, logging instead of throwing on failure.
     */
    public static void deleteQuietly(@Nullable Path dir) {
        if (dir == null)
            return;
        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (Exception e) {
            logger.warn("Failed to clean up LiSSA directory {}: {}", dir, e.getMessage());
        }
    }
}
