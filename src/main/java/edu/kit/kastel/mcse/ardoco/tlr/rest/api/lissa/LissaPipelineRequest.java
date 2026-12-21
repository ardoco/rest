/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa;

import org.jspecify.annotations.Nullable;
import org.springframework.web.multipart.MultipartFile;

import edu.kit.kastel.sdq.lissa.ratlr.knowledge.Artifact.ArtifactType;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The multipart form fields shared by all LiSSA pipeline endpoints. Component names are the form field names.
 * Credentials are not part of it because each endpoint accepts them in its own form field.
 */
public record LissaPipelineRequest(@Schema(description = "The name of the project. At most " + PROJECT_NAME_MAX_LENGTH + " characters.", requiredMode = Schema.RequiredMode.REQUIRED, example = "dronology") @NotBlank @Size(max = PROJECT_NAME_MAX_LENGTH) @Pattern(regexp = PROJECT_NAME_PATTERN, message = "may only contain letters, digits, '.', '_' and '-'") String projectName,

                                   @ArraySchema(schema = @Schema(type = "string", format = "binary"), minItems = 1, arraySchema = @Schema(description = "One or more source artifact files (e.g. requirements/documentation)", requiredMode = Schema.RequiredMode.REQUIRED)) @NotEmpty MultipartFile[] inputSourceArtifacts,

                                   @Schema(description = "The artifact type of the source files", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull ArtifactType sourceArtifactType,

                                   @ArraySchema(schema = @Schema(type = "string", format = "binary"), minItems = 1, arraySchema = @Schema(description = "One or more target artifact files (e.g. source code)", requiredMode = Schema.RequiredMode.REQUIRED)) @NotEmpty MultipartFile[] inputTargetArtifacts,

                                   @Schema(description = "The artifact type of the target files", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull ArtifactType targetArtifactType,

                                   @Schema(description = "JSON object containing additional LiSSA configuration. If not provided, the endpoint's default is used.", types = "object", example = CONFIGURATION_EXAMPLE) @Nullable String configuration) {
    /** Keeps the request ID usable as a Redis key and as part of a directory name. */
    static final String PROJECT_NAME_PATTERN = "[A-Za-z0-9._-]+";
    static final int PROJECT_NAME_MAX_LENGTH = 100;

    private static final String CONFIGURATION_EXAMPLE = """
            {
              "embedding_creator": {
                "name": "bifrost",
                "args": {
                  "model": "ollama/qwen3-embedding:8b"
                }
              },
              "classifier": {
                "name": "reasoning_bifrost",
                "args": {
                  "model": "ollama/qwen3.8:27b"
                }
              }
            }""";
}
