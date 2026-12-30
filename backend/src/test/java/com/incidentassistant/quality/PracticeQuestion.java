package com.incidentassistant.quality;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.ClassPathResource;

/** A question and the prefix of the incidents that describe the same problem, such as "SIM-023-". */
record PracticeQuestion(String set, String text, String type, String sameProblem) {
    static List<PracticeQuestion> all() throws IOException {
        List<PracticeQuestion> questions = new ArrayList<>();
        int problem = 0;
        String type = null;
        for (String part : List.of("1", "2")) {
            String file = new ClassPathResource("practice/incidents-" + part + ".txt")
                    .getContentAsString(StandardCharsets.UTF_8);
            for (String line : file.lines().toList()) {
                if (line.startsWith("@ ")) {
                    problem++;
                    type = line.substring(2).split(" \\| ")[0];
                }
                if (line.startsWith("? "))
                    questions.add(new PracticeQuestion(
                            line.substring(2, 3), line.substring(4).strip(), type, "SIM-%03d-".formatted(problem)));
            }
        }
        return questions;
    }
}
