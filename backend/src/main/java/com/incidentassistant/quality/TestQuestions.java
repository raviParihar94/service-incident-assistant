package com.incidentassistant.quality;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Reads the test questions from quality/questions.txt. */
@Component
class TestQuestions {
    private static final String FILE = "quality/questions.txt";
    private static final String NO_FIX = "NONE";

    List<TestQuestion> of(QuestionSet set) {
        try {
            return new ClassPathResource(FILE)
                    .getContentAsString(StandardCharsets.UTF_8)
                    .lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#"))
                    .map(TestQuestions::parse)
                    .filter(q -> q.set() == set)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static TestQuestion parse(String line) {
        String[] parts = line.split("\\|", 3);
        String expected = parts[1].strip();
        QuestionSet set = QuestionSet.valueOf(parts[0].strip());
        String text = parts[2].strip();
        if (!expected.startsWith(NO_FIX)) return new TestQuestion(set, expected, null, text);
        String type = expected.substring(NO_FIX.length()).replaceFirst("^:", "").strip();
        return new TestQuestion(set, null, type.isEmpty() ? null : type, text);
    }
}
