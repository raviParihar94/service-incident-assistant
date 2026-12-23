package com.incidentassistant.incident;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Ek purane ticket mein kya-kya kiya gaya. Sirf wahi jo ticket mein likha hai, apni taraf se kuch nahi jodta.
 * written: false ho to steps likhe nahi the, solution note ko todkar dikhaye gaye hain.
 */
record StepsFollowed(List<String> steps, boolean written) {
    private static final Pattern MARK = Pattern.compile("^(?:step\\s*\\d+\\s*[:.)-]?|\\d{1,2}[.)]|[-*•])\\s+", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEXT_NUMBER = Pattern.compile("\\s+(?=\\d{1,2}[.)]\\s)");
    private static final Pattern NEXT_ACTION = Pattern.compile(",?\\s+then\\s+|;\\s*|\\R+");

    static StepsFollowed of(String written, String solution) {
        if (written != null && !written.isBlank())
            return new StepsFollowed(written.lines().map(String::strip).flatMap(StepsFollowed::numbered).map(StepsFollowed::clean)
                .filter(s -> !s.isEmpty()).toList(), true);
        if (solution == null) return new StepsFollowed(List.of(), false);
        return new StepsFollowed(Arrays.stream(NEXT_ACTION.split(solution)).map(StepsFollowed::clean).filter(s -> !s.isEmpty()).toList(), false);
    }

    /** "1. Opened 2. Saved" ek hi line mein likha ho to alag karta hai. */
    private static Stream<String> numbered(String line) {
        return line.matches("1[.)]\\s.*") ? NEXT_NUMBER.splitAsStream(line) : Stream.of(line);
    }

    private static String clean(String step) {
        String text = MARK.matcher(step.strip()).replaceFirst("").replaceFirst("\\.$", "");
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
