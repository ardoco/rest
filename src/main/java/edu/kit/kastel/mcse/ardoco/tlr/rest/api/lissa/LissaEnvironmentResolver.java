/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.kit.kastel.mcse.ardoco.llm.util.EnvironmentProvider;
import edu.kit.kastel.mcse.ardoco.llm.util.MapEnvironment;

/**
 * Builds the environment a LiSSA run uses: the server's {@link #DEFAULTS} (endpoints) plus the caller's variables,
 * which are restricted to {@link #ALLOWED_KEYS} (API keys). This prevents callers from redirecting requests, and the
 * API keys sent with them, to hosts of their choosing.
 */
@Component
public class LissaEnvironmentResolver {

    private static final TypeReference<Map<String, String>> STRING_MAP = new TypeReference<>() {
    };

    /** Variables every run starts with. Callers cannot change them. */
    public static final Map<String, String> DEFAULTS = Map.of( //
            "OPENWEBUI_URL", "https://ki-toolbox.scc.kit.edu/api/", //
            "BIFROST_URL", "https://llm.vdl.sdq.kastel.kit.edu/v1");

    /** Variables callers may supply: credentials for providers whose endpoints are fixed. */
    public static final Set<String> ALLOWED_KEYS = Set.of( //
            "OPENAI_API_KEY", "OPENAI_ORGANIZATION_ID", "OPENWEBUI_API_KEY", "BIFROST_API_KEY", "BLABLADOR_API_KEY");

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * @param requestedJson JSON object mapping variable names to values, or null/blank for none
     * @return the environment to run LiSSA with
     * @throws IllegalArgumentException if {@code requestedJson} is not a JSON object with string values or sets a
     *                                  variable that is not allowed
     */
    public EnvironmentProvider resolve(@Nullable String requestedJson) {
        return resolveVariables(parse(requestedJson));
    }

    /**
     * @param requested variable names mapped to values
     * @return the environment to run LiSSA with
     * @throws IllegalArgumentException if {@code requested} sets a variable that is not allowed
     */
    public EnvironmentProvider resolveVariables(Map<String, String> requested) {
        requireOnlyAllowedKeys(requested);

        Map<String, String> environment = new HashMap<>(DEFAULTS);
        environment.putAll(requested);
        return new MapEnvironment(environment);
    }

    private void requireOnlyAllowedKeys(Map<String, String> requested) {
        Set<String> forbidden = new HashSet<>(requested.keySet());
        forbidden.removeAll(ALLOWED_KEYS);
        if (!forbidden.isEmpty()) {
            throw new IllegalArgumentException("Setting %s is not allowed. Allowed variables: %s".formatted(forbidden, new HashSet<>(ALLOWED_KEYS)));
        }
    }

    private Map<String, String> parse(@Nullable String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        Map<String, String> values;
        try {
            values = mapper.readValue(json, STRING_MAP);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "The environment must be a JSON object mapping variable names to string values, e.g. {\"OPENAI_API_KEY\": \"sk-...\"}", e);
        }
        if (values == null || values.containsValue(null)) {
            throw new IllegalArgumentException(
                    "The environment must be a JSON object mapping variable names to non null values, e.g. {\"OPENAI_API_KEY\": \"sk-...\"}");
        }
        return values;
    }
}
