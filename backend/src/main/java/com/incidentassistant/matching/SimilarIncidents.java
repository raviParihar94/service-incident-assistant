package com.incidentassistant.matching;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.incident.IncidentRepository;
import com.incidentassistant.incident.SimilarIncident;
import com.incidentassistant.text.TextNormalizer;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;

/** Past incidents that are closest to a question: by meaning, or by similar words when the AI is not available. */
@Component
public class SimilarIncidents {
    private final IncidentRepository incidents;
    private final MeaningEncoder encoder;
    private final PhraseVectors vectors;
    private final TextNormalizer normalizer;

    SimilarIncidents(
            IncidentRepository incidents, MeaningEncoder encoder, PhraseVectors vectors, TextNormalizer normalizer) {
        this.incidents = incidents;
        this.encoder = encoder;
        this.vectors = vectors;
        this.normalizer = normalizer;
    }

    /** categoryId: only incidents of this type, or null when the type is not known yet. */
    public List<SimilarIncident> find(String text, Long categoryId) {
        String question = normalizer.normalize(text);
        List<SimilarIncident> byMeaning = !vectors.ready()
                ? List.of()
                : encoder.encodeQuestion(question)
                        .map(vector ->
                                incidents.similarByMeaning(Arrays.toString(vector), encoder.modelName(), categoryId))
                        .orElse(List.of());
        return byMeaning.isEmpty() ? incidents.similarByWords(question, categoryId) : byMeaning;
    }
}
