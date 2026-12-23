package com.incidentassistant.ai;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.stereotype.Component;

/** The nomic model needs to know whether a text is a question or a stored sentence. */
@Component
class OllamaMeaningEncoder implements MeaningEncoder {
    private final OllamaClient ollama;
    private final AiSettings settings;

    OllamaMeaningEncoder(OllamaClient ollama, AiSettings settings) {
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
        return encode(phrases.stream().map(p -> "search_document: " + p).toList());
    }

    @Override
    public Optional<float[]> encodeQuestion(String question) {
        return encode(List.of("search_query: " + question)).map(List::getFirst);
    }

    private Optional<List<float[]>> encode(List<String> input) {
        var request = new OllamaApi.EmbeddingsRequest(settings.embedModel(), input, "30m", Map.of(), true, null);
        return ollama.embed(request).filter(vectors -> vectors.size() == input.size());
    }
}
