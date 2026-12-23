package com.incidentassistant.ai;

import java.util.List;
import java.util.Optional;

/** Text ka matlab numbers mein badalta hai. AI na mile to khaali jawab, taaki chat bina ruke chale. */
public interface MeaningEncoder {
    boolean enabled();

    /** Alag model ke numbers aapas mein nahi milaye ja sakte, isliye naam saath rakhte hain. */
    String modelName();

    Optional<List<float[]>> encodePhrases(List<String> phrases);

    Optional<float[]> encodeQuestion(String question);
}
