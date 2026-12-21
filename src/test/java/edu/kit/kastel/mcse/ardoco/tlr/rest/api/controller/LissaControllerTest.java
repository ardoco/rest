/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.controller;

import static edu.kit.kastel.mcse.ardoco.tlr.rest.api.controller.LissaController.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.testcontainers.junit.jupiter.Testcontainers;

import edu.kit.kastel.mcse.ardoco.tlr.rest.ArDoCoRestApplication;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.api_response.TraceLinkType;
import edu.kit.kastel.sdq.lissa.ratlr.knowledge.Artifact.ArtifactType;

@Testcontainers
@SpringBootTest(classes = ArDoCoRestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LissaControllerTest extends AbstractTLRControllerTest {

    private static final String[] HIGH_LEVEL_REQUIREMENTS = { "dronology/requirements/high/RE-8.txt", "dronology/requirements/high/RE-9.txt",
            "dronology/requirements/high/RE-25.txt" };
    private static final String[] LOW_LEVEL_REQUIREMENTS = { "dronology/requirements/low/DD-11.txt", "dronology/requirements/low/DD-18.txt",
            "dronology/requirements/low/DD-19.txt" };

    /** Overrides a single module; all others must keep their defaults. */
    private static final String MINIMAL_CONFIG = """
            {
              "target_store": { "name": "cosine_similarity", "args": { "max_results": "4" } }
            }
            """;

    /**
     * {@link #MINIMAL_CONFIG} plus the fields the server derives from the request. They point to nonexistent paths, so
     * the run only succeeds if they are ignored.
     */
    private static final String CONFIG_WITH_REQUEST_DERIVED_FIELDS = """
            {
              "cache_dir": "./does-not-exist/cache",
              "gold_standard_configuration": { "path": "./does-not-exist/answer.csv", "hasHeader": "true" },
              "source_artifact_provider": { "name": "text", "args": { "artifact_type": "requirement", "path": "./does-not-exist/high" } },
              "target_artifact_provider": { "name": "text", "args": { "artifact_type": "requirement", "path": "./does-not-exist/low" } },
              "target_store": { "name": "cosine_similarity", "args": { "max_results": "4" } }
            }
            """;

    public LissaControllerTest() {
        super(TraceLinkType.LISSA);
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void testRunPipelineAndGetResult_dronology() throws IOException {
        runPipeline_start_and_getResult(buildRequest("dronology", null));
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void testRunPipelineAndWaitForResult_dronology() throws IOException {
        test_runPipelineAndWaitForResult_helper(buildRequest("dronology2", null));
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void testRunPipelineAndWaitForResult_withMinimalConfig() throws IOException {
        test_runPipelineAndWaitForResult_helper(buildRequest("minimal-config", MINIMAL_CONFIG));
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void testRunPipelineAndWaitForResult_ignoresRequestDerivedConfigFields() throws IOException {
        test_runPipelineAndWaitForResult_helper(buildRequest("request-derived-config", CONFIG_WITH_REQUEST_DERIVED_FIELDS));
    }

    @Override
    protected HttpEntity<MultiValueMap<String, Object>> prepareRequestEntityForEmptyFileTest(String projectName) {
        LinkedMultiValueMap<String, Object> parameters = new LinkedMultiValueMap<>();
        parameters.add(PROJECT_NAME_PARAMETER, projectName);
        parameters.add(SOURCE_ARTIFACTS_PARAMETER, new ClassPathResource("emptyFile.txt"));
        parameters.add(SOURCE_ARTIFACT_TYPE_PARAMETER, ArtifactType.REQUIREMENT.toString());
        parameters.add(TARGET_ARTIFACTS_PARAMETER, new ClassPathResource("emptyFile.txt"));
        parameters.add(TARGET_ARTIFACT_TYPE_PARAMETER, ArtifactType.REQUIREMENT.toString());
        return multipart(parameters);
    }

    /** Dronology high-level to low-level requirements, optionally with an additional configuration. */
    private static HttpEntity<MultiValueMap<String, Object>> buildRequest(String projectName, @Nullable String configuration) {
        LinkedMultiValueMap<String, Object> parameters = new LinkedMultiValueMap<>();
        parameters.add(PROJECT_NAME_PARAMETER, projectName);
        for (String path : HIGH_LEVEL_REQUIREMENTS) {
            parameters.add(SOURCE_ARTIFACTS_PARAMETER, new ClassPathResource(path));
        }
        parameters.add(SOURCE_ARTIFACT_TYPE_PARAMETER, ArtifactType.REQUIREMENT.toString());
        for (String path : LOW_LEVEL_REQUIREMENTS) {
            parameters.add(TARGET_ARTIFACTS_PARAMETER, new ClassPathResource(path));
        }
        parameters.add(TARGET_ARTIFACT_TYPE_PARAMETER, ArtifactType.REQUIREMENT.toString());
        if (configuration != null) {
            parameters.add(ADDITIONAL_CONFIGURATION_PARAMETER, configuration);
        }
        return multipart(parameters);
    }

    private static HttpEntity<MultiValueMap<String, Object>> multipart(MultiValueMap<String, Object> parameters) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        return new HttpEntity<>(parameters, headers);
    }
}
