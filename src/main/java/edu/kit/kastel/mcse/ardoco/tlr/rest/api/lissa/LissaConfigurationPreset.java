/* Licensed under MIT 2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.lissa;

/**
 * The module defaults a configuration starts from, before caller-supplied overrides are applied.
 */
public enum LissaConfigurationPreset {
    /** Mock embeddings and classifier; no LLM is called. */
    MOCK,
    /** Embeddings and a reasoning classifier served by Bifrost; requires {@code BIFROST_API_KEY}. */
    BIFROST
}
