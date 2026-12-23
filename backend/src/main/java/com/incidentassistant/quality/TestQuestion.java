package com.incidentassistant.quality;

/** expected is null when the question has no approved fix. */
record TestQuestion(QuestionSet set, String expected, String text) {
    boolean hasFix() {
        return expected != null;
    }
}
