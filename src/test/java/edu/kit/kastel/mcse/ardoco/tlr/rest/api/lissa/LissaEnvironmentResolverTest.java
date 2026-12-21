/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import edu.kit.kastel.mcse.ardoco.llm.util.EnvironmentProvider;

/**
 * Tests for {@link LissaEnvironmentResolver} to ensure no malicious values may be accepted.
 */
class LissaEnvironmentResolverTest {

    private static final String OPENWEBUI_URL_DEFAULT_URL = LissaEnvironmentResolver.DEFAULTS.get("OPENWEBUI_URL");

    private final LissaEnvironmentResolver resolver = new LissaEnvironmentResolver();

    @Test
    void addsAllowedKeysToDefaults() {
        String key = "OPENAI_API_KEY";
        assertFalse(LissaEnvironmentResolver.DEFAULTS.containsKey(key));
        assertTrue(LissaEnvironmentResolver.ALLOWED_KEYS.contains(key));
        EnvironmentProvider env = resolver.resolve("{\"" + key + "\": \"k\"}");
        assertEquals(OPENWEBUI_URL_DEFAULT_URL, env.getenv("OPENWEBUI_URL"));
        assertEquals("k", env.getenv(key));
    }

    @Test
    void withoutVariablesUsesDefaults() {
        assertEquals(OPENWEBUI_URL_DEFAULT_URL, resolver.resolve(null).getenv("OPENWEBUI_URL"));
        assertEquals(OPENWEBUI_URL_DEFAULT_URL, resolver.resolve(" ").getenv("OPENWEBUI_URL"));
    }

    @Test
    void cannotOverrideEndpoints() {
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("{\"OPENWEBUI_URL\": \"https://evil.example\"}"));
    }

    @Test
    void cannotSetUnlistedVariables() {
        String key = "FUTURE_KEY";
        assertFalse(LissaEnvironmentResolver.ALLOWED_KEYS.contains(key));
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("{\"" + key + "\": \"redis://evil" + ".example\"}"));
    }

    @Test
    void malformedJsonIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("[1, 2]"));
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("{\"OPENWEBUI_API_KEY\": null}"));
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("OPENWEBUI_API_KEY=123"));
    }
}
