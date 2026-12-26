package com.incidentassistant.incident;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * What was done in a past ticket. Contains only what the ticket says and adds nothing.
 * written: false when no steps were written and the solution note was split instead.
 */
record StepsFollowed(List<String> steps, boolean written) {
    private static final Pattern MARK =
            Pattern.compile("^(?:step\\s*\\d+\\s*[:.)-]?|\\d{1,2}[.)]|[-*•])\\s+", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEXT_NUMBER = Pattern.compile("\\s+(?=\\d{1,2}[.)]\\s)");
    private static final Pattern NEXT_ACTION = Pattern.compile(",?\\s+then\\s+|;\\s*|\\R+");

    static StepsFollowed of(String written, String solution) {
        if (written != null && !written.isBlank())
            return new StepsFollowed(
                    written.lines()
                            .map(String::strip)
                            .flatMap(StepsFollowed::numbered)
                            .map(StepsFollowed::clean)
                            .filter(s -> !s.isEmpty())
                            .toList(),
                    true);
        if (solution == null) return new StepsFollowed(List.of(), false);
        return new StepsFollowed(
                Arrays.stream(NEXT_ACTION.split(solution))
                        .map(StepsFollowed::clean)
                        .filter(s -> !s.isEmpty())
                        .toList(),
                false);
    }

    /** Separates steps written on one line, such as "1. Opened 2. Saved". */
    private static Stream<String> numbered(String line) {
        return line.matches("1[.)]\\s.*") ? NEXT_NUMBER.splitAsStream(line) : Stream.of(line);
    }

    private static String clean(String step) {
        String text = MARK.matcher(step.strip()).replaceFirst("").replaceFirst("\\.$", "");
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
