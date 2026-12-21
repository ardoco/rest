/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import edu.kit.kastel.mcse.ardoco.llm.util.Bifrost;
import edu.kit.kastel.mcse.ardoco.llm.util.EnvironmentProvider;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.ArDoCoApiResult;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.ArdocoResultResponse;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.TraceLinkType;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.converter.FileConverter;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.exception.FileConversionException;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa.LissaConfigurationPreset;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa.LissaEnvironmentResolver;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa.LissaPipelineRequest;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.messages.ResultMessages;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.service.LissaService;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.service.ResultService;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.util.HashGenerator;
import edu.kit.kastel.sdq.lissa.ratlr.knowledge.Artifact.ArtifactType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@Tag(name = "LiSSA TraceLinkRecovery")
@RequestMapping("/api/lissa")
@RestController
public class LissaController {

    // Form field names; all but the credentials must match the component names of LissaPipelineRequest.
    public static final String PROJECT_NAME_PARAMETER = "projectName";
    public static final String SOURCE_ARTIFACTS_PARAMETER = "inputSourceArtifacts";
    public static final String SOURCE_ARTIFACT_TYPE_PARAMETER = "sourceArtifactType";
    public static final String TARGET_ARTIFACTS_PARAMETER = "inputTargetArtifacts";
    public static final String TARGET_ARTIFACT_TYPE_PARAMETER = "targetArtifactType";
    public static final String ADDITIONAL_CONFIGURATION_PARAMETER = "configuration";
    public static final String API_KEYS_PARAMETER = "apiKeys";
    public static final String BIFROST_API_KEY_PARAMETER = "bifrostApiKey";

    private static final String API_KEYS_DESCRIPTION = "JSON object with the caller's own API keys, mapping environment variable names to values. Endpoints are fixed by the server.";
    private static final String BIFROST_API_KEY_DESCRIPTION = "Your VDL Bifrost API key";
    private static final String API_KEY_EXAMPLE = """
            {
              "OPENAI_API_KEY": "sk-...",
              "OPENAI_ORGANIZATION_ID": "",
              "OPENWEBUI_API_KEY": "",
              "BIFROST_API_KEY": "",
              "BLABLADOR_API_KEY": ""
            }""";
    private static final Logger logger = LoggerFactory.getLogger(LissaController.class);

    private final LissaService service;
    private final LissaEnvironmentResolver environmentResolver;

    @Autowired
    private ResultService resultService;

    public LissaController(LissaService service, LissaEnvironmentResolver environmentResolver) {
        this.service = service;
        this.environmentResolver = environmentResolver;
    }

    @Operation(summary = "Starts the LiSSA processing pipeline", description = "Starts the LiSSA trace link recovery pipeline for the given source and target artifacts. Multiple files may be uploaded per side; each side's artifact type must be specified explicitly.")
    @PostMapping(value = "/start", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArdocoResultResponse> runPipeline(@Valid @ParameterObject @ModelAttribute LissaPipelineRequest request,
            @Parameter(description = API_KEYS_DESCRIPTION, schema = @Schema(types = "object", example = API_KEY_EXAMPLE)) @RequestPart(name = API_KEYS_PARAMETER, required = false) @Nullable String apiKeys) {
        return respondImmediately(startPipeline(request, LissaConfigurationPreset.MOCK, environmentResolver.resolve(apiKeys)));
    }

    @Operation(summary = "Starts the LiSSA processing pipeline and waits until the result is obtained")
    @PostMapping(value = "/start-and-wait", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArdocoResultResponse> runPipelineAndWaitForResult(@Valid @ParameterObject @ModelAttribute LissaPipelineRequest request,
            @Parameter(description = API_KEYS_DESCRIPTION, schema = @Schema(types = "object", example = API_KEY_EXAMPLE)) @RequestPart(name = API_KEYS_PARAMETER, required = false) @Nullable String apiKeys) {
        return respondWhenDone(startPipeline(request, LissaConfigurationPreset.MOCK, environmentResolver.resolve(apiKeys)));
    }

    @Operation(summary = "Starts the LiSSA processing pipeline using Bifrost", description = "Like /start, but embeddings and the reasoning classifier default to models served by Bifrost.")
    @PostMapping(value = "/bifrost/start", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArdocoResultResponse> runBifrostPipeline(@Valid @ParameterObject @ModelAttribute LissaPipelineRequest request,
            @Parameter(description = BIFROST_API_KEY_DESCRIPTION) @RequestPart(BIFROST_API_KEY_PARAMETER) @NotBlank String bifrostApiKey) {
        return respondImmediately(startPipeline(request, LissaConfigurationPreset.BIFROST, bifrostEnvironment(bifrostApiKey)));
    }

    @Operation(summary = "Starts the LiSSA processing pipeline using Bifrost and waits until the result is obtained")
    @PostMapping(value = "/bifrost/start-and-wait", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArdocoResultResponse> runBifrostPipelineAndWaitForResult(@Valid @ParameterObject @ModelAttribute LissaPipelineRequest request,
            @Parameter(description = BIFROST_API_KEY_DESCRIPTION) @RequestPart(BIFROST_API_KEY_PARAMETER) @NotBlank String bifrostApiKey) {
        return respondWhenDone(startPipeline(request, LissaConfigurationPreset.BIFROST, bifrostEnvironment(bifrostApiKey)));
    }

    private EnvironmentProvider bifrostEnvironment(String bifrostApiKey) {
        return environmentResolver.resolveVariables(Map.of(Bifrost.API_KEY_VARIABLE, bifrostApiKey));
    }

    private ResponseEntity<ArdocoResultResponse> respondImmediately(PipelineStart start) {
        return buildResponse(start.id(), start.result(), ResultMessages.RESULT_IS_BEING_PROCESSED, HttpStatus.OK);
    }

    private ResponseEntity<ArdocoResultResponse> respondWhenDone(PipelineStart start) {
        Optional<ArDoCoApiResult> result = start.result();
        if (result.isEmpty()) {
            result = resultService.waitForResult(start.id());
        }
        return buildResponse(start.id(), result, ResultMessages.REQUEST_TIMED_OUT_START_AND_WAIT, HttpStatus.ACCEPTED);
    }

    private ResponseEntity<ArdocoResultResponse> buildResponse(String id, Optional<ArDoCoApiResult> result, String pendingMessage, HttpStatus pendingStatus) {
        ArdocoResultResponse response;
        if (result.isEmpty()) {
            response = new ArdocoResultResponse(id, pendingStatus, pendingMessage);
        } else {
            response = new ArdocoResultResponse(id, HttpStatus.OK, result.get(), ResultMessages.RESULT_IS_READY);
        }
        return new ResponseEntity<>(response, response.getStatus());
    }

    private record PipelineStart(String id, Optional<ArDoCoApiResult> result) {
    }

    /**
     * Stores the uploads in a fresh directory owned by this request (so concurrent requests with equally named files
     * cannot interfere) and hands it to the service, which deletes it once it is no longer needed.
     */
    private PipelineStart startPipeline(LissaPipelineRequest request, LissaConfigurationPreset preset, EnvironmentProvider environment) {
        logger.info("Received request to start LiSSA processing pipeline ({}) for project: {}", preset, request.projectName());

        Path uploadDir;
        try {
            uploadDir = Files.createTempDirectory("lissa-upload-");
        } catch (IOException e) {
            throw new FileConversionException("Failed to create upload directory: " + e.getMessage(), e);
        }

        List<File> sourceFiles;
        List<File> targetFiles;
        try {
            sourceFiles = convertToFiles(request.inputSourceArtifacts(), uploadDir.resolve("source"));
            targetFiles = convertToFiles(request.inputTargetArtifacts(), uploadDir.resolve("target"));
        } catch (RuntimeException e) {
            LissaService.deleteQuietly(uploadDir);
            throw e;
        }
        String id = generateRequestId(request, sourceFiles, targetFiles, preset);
        Optional<ArDoCoApiResult> result = service.runPipeline(sourceFiles, request.sourceArtifactType(), targetFiles, request.targetArtifactType(), uploadDir,
                id, preset, request.configuration(), environment);
        return new PipelineStart(id, result);
    }

    private List<File> convertToFiles(MultipartFile[] multipartFiles, Path directory) {
        logger.debug("Converting {} multipart files to files...", multipartFiles.length);
        List<File> files = new ArrayList<>();
        for (MultipartFile multipartFile : multipartFiles) {
            files.add(FileConverter.convertMultipartFileToFile(multipartFile, directory));
        }
        return files;
    }

    /**
     * Derives the request ID from everything that influences the result: the preset, the configuration, and for each
     * side its artifact type plus the name and content of every file (LiSSA uses file names as artifact IDs).
     */
    private String generateRequestId(LissaPipelineRequest request, List<File> sourceFiles, List<File> targetFiles, LissaConfigurationPreset preset) {
        StringBuilder key = new StringBuilder();
        key.append("preset=").append(preset.name()).append('\n');
        appendSide(key, "source", request.sourceArtifactType(), sourceFiles);
        appendSide(key, "target", request.targetArtifactType(), targetFiles);
        String configuration = request.configuration();
        if (configuration != null && !configuration.isBlank()) {
            key.append("configuration=").append(configuration).append('\n');
        }
        return TraceLinkType.LISSA.getKeyPrefix() + "-" + request.projectName() + HashGenerator.getMD5HashFromString(key.toString());
    }

    private static void appendSide(StringBuilder key, String side, ArtifactType type, List<File> files) {
        key.append(side).append(".type=").append(type.name()).append('\n');
        files.stream()
                .sorted(Comparator.comparing(File::getName))
                .forEach(file -> key.append(side)
                        .append(".file=")
                        .append(file.getName())
                        .append(':')
                        .append(HashGenerator.getMD5HashFromFiles(List.of(file)))
                        .append('\n'));
    }

}
