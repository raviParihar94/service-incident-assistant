package com.incidentassistant.quality;

/** expected null ho to is sawaal ka approved fix nahi hai. */
record TestQuestion(QuestionSet set, String expected, String text) {
    boolean hasFix() {
        return expected != null;
    }
}
