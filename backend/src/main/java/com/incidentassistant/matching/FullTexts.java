package com.incidentassistant.matching;

import com.incidentassistant.text.SolutionNote;
import com.incidentassistant.text.TextNormalizer;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Writes title, solution and steps of each incident into one text. Users often describe a problem with the words of its
 * solution. Closing notes that say nothing are left out, because they would make unrelated incidents alike.
 */
@Component
class FullTexts {
    private record Incident(long id, String title, String solution, String steps) {}

    private final JdbcClient jdbc;
    private final TextNormalizer normalizer;

    FullTexts(JdbcClient jdbc, TextNormalizer normalizer) {
        this.jdbc = jdbc;
        this.normalizer = normalizer;
    }

    void fillMissing() {
        List<Incident> missing = jdbc.sql(
                        "select id, title, resolution_notes, steps from tickets where full_text is null")
                .query((rs, i) -> new Incident(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("resolution_notes"),
                        rs.getString("steps")))
                .list();
        for (Incident incident : missing)
            jdbc.sql("update tickets set full_text = :text where id = :id")
                    .param("text", normalizer.normalize(join(incident.title(), incident.solution(), incident.steps())))
                    .param("id", incident.id())
                    .update();
    }

    static String join(String title, String solution, String steps) {
        return Stream.of(title, SolutionNote.usefulOrNull(solution), steps)
                .filter(Objects::nonNull)
                .flatMap(String::lines)
                .map(sentence -> sentence.strip().replaceAll("[. ]+$", ""))
                .filter(sentence -> !sentence.isEmpty())
                .collect(Collectors.joining(". "));
    }
}
