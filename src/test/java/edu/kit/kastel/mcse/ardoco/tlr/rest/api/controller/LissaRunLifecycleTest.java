/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.controller;

import static edu.kit.kastel.mcse.ardoco.tlr.rest.api.controller.LissaController.*;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.testcontainers.junit.jupiter.Testcontainers;

import edu.kit.kastel.mcse.ardoco.tlr.rest.ArDoCoRestApplication;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.TraceLinkType;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa.LissaEvaluationConfigurationFactory;
import edu.kit.kastel.sdq.lissa.ratlr.configuration.EvaluationConfiguration;
import edu.kit.kastel.sdq.lissa.ratlr.knowledge.Artifact.ArtifactType;

/**
 * Verifies how LiSSA runs are executed: runs do not share files and leave nothing behind, and identical requests reuse
 * a run instead of recomputing it.
 */
@Testcontainers
@SpringBootTest(classes = ArDoCoRestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LissaRunLifecycleTest extends AbstractTLRControllerTest {

    /** The statistics report and trace link CSV LiSSA writes into the current working directory. */
    private static final String LISSA_OUTPUT_GLOB = "{results,traceLinks}-in_memory_configuration.json_*.{md,csv}";

    /** Spy on the point where each run receives its input files and working directory. */
    @MockitoSpyBean
    private LissaEvaluationConfigurationFactory configFactory;

    LissaRunLifecycleTest() {
        super(TraceLinkType.LISSA);
    }

    /**
     * Two requests upload equally named files with different contents. Both runs are held until both requests have
     * stored their uploads, so they reliably overlap.
     */
    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void concurrentRunsAreIsolatedAndCleanedUp() throws Exception {
        CountDownLatch bothUploaded = new CountDownLatch(1);
        Map<Path, Run> runsByWorkingDir = new ConcurrentHashMap<>();
        doAnswer(invocation -> {
            bothUploaded.await(1, TimeUnit.MINUTES);
            List<File> sourceFiles = invocation.getArgument(0);
            Path workingDir = invocation.getArgument(4);
            String content = Files.readString(sourceFiles.getFirst().toPath());
            EvaluationConfiguration config = (EvaluationConfiguration) invocation.callRealMethod();
            runsByWorkingDir.put(workingDir, new Run(workingDir, Path.of(config.cacheDir()), sourceFiles.getFirst().toPath(), content));
            return config;
        }).when(configFactory).build(any(), any(), any(), any(), any(), any(), any());

        String idA = startNewPipeline_test(request("isolation-a", "Content A.")).getRequestId();
        String idB = startNewPipeline_test(request("isolation-b", "Content B.")).getRequestId();
        bothUploaded.countDown();
        waitForResultUntilReady_test(idA);
        waitForResultUntilReady_test(idB);

        Run runA = runFor(runsByWorkingDir, idA);
        Run runB = runFor(runsByWorkingDir, idB);
        assertEquals("Content A.", runA.content());
        assertEquals("Content B.", runB.content());
        assertNotEquals(runA.workingDir(), runB.workingDir());

        // Cleanup runs right after the result is stored, hence the short wait.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            for (Run run : List.of(runA, runB)) {
                for (Path path : List.of(run.workingDir(), run.cacheDir(), run.upload())) {
                    assertTrue(Files.notExists(path), "not deleted: " + path);
                }
            }
        });
        try (DirectoryStream<Path> lissaOutputs = Files.newDirectoryStream(Path.of("").toAbsolutePath(), LISSA_OUTPUT_GLOB)) {
            assertFalse(lissaOutputs.iterator().hasNext(), "LiSSA output files left in the working directory");
        }

        redisAccessor.deleteResult(idA);
        redisAccessor.deleteResult(idB);
    }

    /**
     * An identical request reuses the existing run, both while it is still in progress and once its result is stored.
     */
    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void identicalRequestsReuseTheRun() throws Exception {
        CountDownLatch duplicateSent = new CountDownLatch(1);
        doAnswer(invocation -> {
            duplicateSent.await(1, TimeUnit.MINUTES);
            return invocation.callRealMethod();
        }).when(configFactory).build(any(), any(), any(), any(), any(), any(), any());

        HttpEntity<MultiValueMap<String, Object>> request = request("reuse", "Content C.");
        String id = startNewPipeline_test(request).getRequestId();
        // Sent while the first run is held, so it must join that run.
        assertEquals(id, startNewPipeline_test(request).getRequestId());
        duplicateSent.countDown();
        waitForResultUntilReady_test(id);
        // Sent after the run, so it must be answered from the stored result.
        runPipeLineDirectlyHasResult_test(request);

        verify(configFactory, times(1)).build(any(), any(), any(), any(), any(), any(), any());
        redisAccessor.deleteResult(id);
    }

    @Override
    protected HttpEntity<MultiValueMap<String, Object>> prepareRequestEntityForEmptyFileTest(String projectName) {
        return request(projectName, "");
    }

    private record Run(Path workingDir, Path cacheDir, Path upload, String content) {
    }

    /** Working directories are named {@code lissa-<request id><random suffix>}. */
    private static Run runFor(Map<Path, Run> runsByWorkingDir, String requestId) {
        return runsByWorkingDir.values()
                .stream()
                .filter(run -> run.workingDir().getFileName().toString().startsWith("lissa-" + requestId))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no run recorded for " + requestId));
    }

    /** Uploads {@code content} as both source and target, under file names that are the same for every request. */
    private static HttpEntity<MultiValueMap<String, Object>> request(String projectName, String content) {
        LinkedMultiValueMap<String, Object> parameters = new LinkedMultiValueMap<>();
        parameters.add(PROJECT_NAME_PARAMETER, projectName);
        parameters.add(SOURCE_ARTIFACTS_PARAMETER, file("source.txt", content));
        parameters.add(SOURCE_ARTIFACT_TYPE_PARAMETER, ArtifactType.REQUIREMENT.toString());
        parameters.add(TARGET_ARTIFACTS_PARAMETER, file("target.txt", content));
        parameters.add(TARGET_ARTIFACT_TYPE_PARAMETER, ArtifactType.REQUIREMENT.toString());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        return new HttpEntity<>(parameters, headers);
    }

    private static ByteArrayResource file(String name, String content) {
        return new ByteArrayResource(content.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return name;
            }
        };
    }
}
