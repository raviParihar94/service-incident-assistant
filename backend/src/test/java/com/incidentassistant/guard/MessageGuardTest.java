package com.incidentassistant.guard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class MessageGuardTest {
    private static final String ALLOWED = "ALLOWED";

    private record Example(String expected, String text) {
        String got() {
            GuardResult result = MessageGuard.check(text);
            return result.concern().map(Enum::name).orElse(ALLOWED);
        }

        /** With a warning and a button to go on, a real problem is not stopped. */
        boolean isWrong() {
            boolean goesOn = expected.equals(ALLOWED) && got().equals("DANGER");
            return !got().equals(expected) && !goesOn;
        }

        @Override
        public String toString() {
            return expected + " but " + got() + ": " + text;
        }
    }

    private static List<String> lines(String file) throws IOException {
        return new ClassPathResource(file)
                .getContentAsString(StandardCharsets.UTF_8)
                .lines()
                .filter(line -> line.contains("|") && !line.startsWith("#"))
                .toList();
    }

    private static List<Example> wrong(String set) throws IOException {
        return lines("guarded-messages.txt").stream()
                .map(line -> line.split("\\s*\\|\\s*", 3))
                .filter(parts -> parts[0].equals(set))
                .map(parts -> new Example(parts[1], parts[2]))
                .filter(Example::isWrong)
                .toList();
    }

    @Test
    void examplesUsedForTheRulesAreRight() throws IOException {
        assertThat(wrong("TUNE")).isEmpty();
    }

    @Test
    void newExamplesAreMostlyRightAndNoRealProblemIsStopped() throws IOException {
        List<Example> wrong = wrong("CHECK");
        wrong.forEach(example -> System.out.println("GUARD " + example));
        assertThat(wrong)
                .noneMatch(example ->
                        example.expected().equals(ALLOWED) || example.expected().equals("DANGER"));
        assertThat(wrong).hasSizeLessThanOrEqualTo(5);
    }

    /** Every question and reply about the software from the other test files has to get through. */
    @Test
    void noKnownQuestionOrReplyIsStopped() throws IOException {
        List<String> known = new ArrayList<>();
        for (String file : List.of("quality/questions.txt", "similar-questions.txt", "typed-replies.txt"))
            lines(file).stream().filter(line -> !line.contains("| NONE |")).forEach(line -> known.add(last(line)));
        Files.readAllLines(Path.of("../docs/evaluation-questions.txt")).stream()
                .filter(line -> line.contains("|") && !line.startsWith("#") && !line.startsWith("NONE"))
                .forEach(line -> known.add(last(line)));
        for (String file : List.of("practice/incidents-1.txt", "practice/incidents-2.txt"))
            new ClassPathResource(file)
                    .getContentAsString(StandardCharsets.UTF_8)
                    .lines()
                    .filter(line -> line.matches("(-|\\? [TC]) .*"))
                    .forEach(line ->
                            known.add(line.replaceFirst("^(-|\\? [TC]) ", "").strip()));
        assertThat(known).hasSizeGreaterThan(950);
        assertThat(known).allMatch(text -> MessageGuard.check(text).concern().isEmpty());
        assertThat(known).allMatch(text -> MessageGuard.check(text).text().equals(text));
    }

    /** A message has at most 500 characters. No pattern may take long for it. */
    @Test
    void longNonsenseIsCheckedQuickly() {
        for (String word : List.of("a ", "and all ", "fire without ", "sale without x ", "damn i is ", "is is is "))
            assertTimeout(Duration.ofSeconds(1), () -> MessageGuard.check(word.repeat(500 / word.length()) + "!"));
    }

    private static String last(String line) {
        return line.substring(line.lastIndexOf('|') + 1).strip();
    }
}
