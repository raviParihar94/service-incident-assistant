package com.incidentassistant.quality;

/**
 * expected: the right problem, null when it has no approved fix. type: then the right type of incident, null if
 * the question is off-topic.
 */
record TestQuestion(QuestionSet set, String expected, String type, String text) {
    boolean hasFix() {
        return expected != null;
    }
}
