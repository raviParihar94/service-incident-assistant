package com.incidentassistant.ai;

import com.incidentassistant.ai.AiCall.Purpose;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.stereotype.Component;

/** The nomic model needs to know whether a text is a question or a stored sentence. */
@Component
class OllamaMeaningEncoder implements MeaningEncoder {
    private static final int REMEMBERED = 200;

    private final OllamaClient ollama;
    private final AiSettings settings;
    private final AiCallListener listener;
    /** The chat needs the same question again for every step, so recent ones are kept. */
    private final Map<String, float[]> recent = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, float[]> eldest) {
            return size() > REMEMBERED;
        }
    });

    OllamaMeaningEncoder(OllamaClient ollama, AiSettings settings, AiCallListener listener) {
        this.listener = listener;
        this.ollama = ollama;
        this.settings = settings;
    }

    @Override
    public boolean enabled() {
        return settings.enabled();
    }

    @Override
    public String modelName() {
        return settings.embedModel();
    }

    @Override
    public Optional<List<float[]>> encodePhrases(List<String> phrases) {
        return encode(
                Purpose.INCIDENTS,
                phrases.stream().map(p -> "search_document: " + p).toList());
    }

    @Override
    public Optional<float[]> encodeQuestion(String question) {
        float[] known = recent.get(question);
        if (known != null) {
            listener.on(AiCall.remembered(Purpose.QUESTION, settings.embedModel()));
            return Optional.of(known);
        }
        Optional<float[]> encoded =
                encode(Purpose.QUESTION, List.of("search_query: " + question)).map(List::getFirst);
        encoded.ifPresent(vector -> recent.put(question, vector));
        return encoded;
    }

    private Optional<List<float[]>> encode(Purpose purpose, List<String> input) {
        var request = new OllamaApi.EmbeddingsRequest(settings.embedModel(), input, "30m", Map.of(), true, null);
        return ollama.embed(purpose, request).filter(vectors -> vectors.size() == input.size());
    }
}
