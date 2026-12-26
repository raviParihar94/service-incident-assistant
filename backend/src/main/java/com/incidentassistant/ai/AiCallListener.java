package com.incidentassistant.ai;

/** Gets every call to the AI, so that somebody can see what it was used for and what it cost. */
public interface AiCallListener {
    void on(AiCall call);
}
