package com.incidentassistant.matching;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;

/** Sharing words with a known problem is not enough to start its fix. The question must be about the same thing. */
class SimilarQuestionsTest extends ApiTest {
    @Autowired
    ProblemMatcher matcher;

    private record Question(String set, String expected, String text) {}

    private static List<Question> questions(String set, boolean hasFix) throws IOException {
        return new ClassPathResource("similar-questions.txt")
                .getContentAsString(StandardCharsets.UTF_8)
                .lines()
                .filter(l -> !l.startsWith("#"))
                .map(l -> l.split("\\s*\\|\\s*"))
                .map(p -> new Question(p[0], p[1], p[2]))
                .filter(q -> q.set().equals(set) && q.expected().equals("NONE") != hasFix)
                .toList();
    }

    private String started(Question question) {
        return matcher.match(question.text(), false) instanceof MatchResult.Clear(String problem) ? problem : null;
    }

    private List<String> wrong(String set) throws IOException {
        return questions(set, false).stream()
                .filter(q -> started(q) != null)
                .map(q -> q.text() + " -> " + started(q))
                .toList();
    }

    @Test
    void questionsAboutSomethingElseDoNotStartAFix() throws IOException {
        assertThat(wrong("TUNE")).isEmpty();
    }

    @Test
    void newQuestionsAboutSomethingElseDoNotStartAFix() throws IOException {
        assertThat(wrong("CHECK")).hasSizeLessThanOrEqualTo(1);
    }

    @Test
    void normalQuestionsStillStartTheRightFix() throws IOException {
        List<Question> all = questions("CHECK", true);
        assertThat(all.stream().filter(q -> q.expected().equals(started(q)))).hasSizeGreaterThanOrEqualTo(27);
        assertThat(all.stream().filter(q -> started(q) != null && !q.expected().equals(started(q))))
                .isEmpty();
    }
}
