package com.incidentassistant.quality;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** A wrong label would make the measurement of the search wrong without anybody noticing. */
class PracticeDataTest {
    private static List<String> lines(String start) throws IOException {
        List<String> found = new ArrayList<>();
        for (String part : List.of("1", "2"))
            read("practice/incidents-" + part + ".txt")
                    .lines()
                    .filter(line -> line.startsWith(start))
                    .forEach(found::add);
        return found;
    }

    private static String read(String file) throws IOException {
        return new ClassPathResource(file).getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void thereAreEnoughIncidentsAndNoTitleTwice() throws IOException {
        List<String> titles = lines("- ");
        assertThat(titles).hasSizeGreaterThanOrEqualTo(500).doesNotHaveDuplicates();
        assertThat(titles).hasSize(5 * lines("@ ").size());
        assertThat(lines("> ")).hasSameSizeAs(lines("@ "));
    }

    @Test
    void everyProblemHasOneQuestionToTuneAndOneToMeasure() throws IOException {
        var setsOfProblem = PracticeQuestion.all().stream()
                .collect(Collectors.groupingBy(
                        PracticeQuestion::sameProblem, Collectors.mapping(PracticeQuestion::set, Collectors.toList())));
        assertThat(setsOfProblem).hasSameSizeAs(lines("@ "));
        assertThat(setsOfProblem.values()).allSatisfy(sets -> assertThat(sets).containsExactly("T", "C"));
    }

    @Test
    void theMigrationIsMadeFromTheseFiles() throws IOException {
        String sql = read("db/practice/R__practice_incidents.sql");
        assertThat(lines("- "))
                .allSatisfy(line -> assertThat(sql)
                        .as("Run: node scripts/make-practice-data.mjs")
                        .contains("'" + line.substring(2).replace("'", "''") + "'"));
    }
}
