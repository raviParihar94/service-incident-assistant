package com.incidentassistant.ai;

import java.util.List;
import java.util.Optional;

/** Turns the meaning of a text into numbers. Empty when the AI is not available, so the chat can go on. */
public interface MeaningEncoder {
    boolean enabled();

    /** Numbers from different models cannot be compared, so the model name is stored with them. */
    String modelName();

    Optional<List<float[]>> encodePhrases(List<String> phrases);

    Optional<float[]> encodeQuestion(String question);
}
