package com.incidentassistant.observe;

/** question: the masked text, or the name of the action. */
public record Asked(String user, Input input, String question) {
    public enum Input {
        TYPED,
        BUTTON,
        SIMPLER_WORDS
    }
}
