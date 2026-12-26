package com.incidentassistant.ai;

/** remembered: the answer was still known, so the model was not asked and no tokens were used. */
public record AiCall(
        Purpose purpose,
        String model,
        int inputTokens,
        int outputTokens,
        int durationMs,
        boolean ok,
        boolean remembered) {
    /** QUESTION: the meaning of a question. INCIDENTS: the meaning of fixes and past incidents. */
    public enum Purpose {
        QUESTION,
        INCIDENTS,
        SIMPLER_WORDS
    }

    static AiCall remembered(Purpose purpose, String model) {
        return new AiCall(purpose, model, 0, 0, 0, true, true);
    }
}
