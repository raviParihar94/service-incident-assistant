package com.incidentassistant.ai;

import java.util.Optional;

/** Approved step ko aur aasan shabdon mein likhta hai. Band ho ya jawab bharose layak na ho to khaali. */
public interface StepRewriter {
    String modelName();

    Optional<String> rewrite(String instruction, String explanation, String question);
}
