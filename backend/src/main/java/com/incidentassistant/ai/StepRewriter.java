package com.incidentassistant.ai;

import java.util.Optional;

/** Rewrites an approved step in simpler words. Empty when switched off or when the answer cannot be trusted. */
public interface StepRewriter {
    String modelName();

    boolean enabled();

    Optional<String> rewrite(String instruction, String explanation, String question);
}
