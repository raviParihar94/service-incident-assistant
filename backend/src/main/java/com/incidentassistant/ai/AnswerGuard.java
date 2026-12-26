package com.incidentassistant.ai;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Rejects an AI answer that contains a number, code or link that was not in the source. */
final class AnswerGuard {
    private static final int MAX_LENGTH = 500;
    private static final Pattern NUMBER = Pattern.compile("[\\w-]*\\d[\\w-]*");
    private static final Pattern LINK = Pattern.compile("(?i)https?:|www\\.|\\S+@\\S+");

    private AnswerGuard() {}

    static boolean isSafe(String answer, String source) {
        if (answer.isBlank()
                || answer.length() > MAX_LENGTH
                || LINK.matcher(answer).find()) return false;
        Set<String> known = new HashSet<>();
        NUMBER.matcher(source.toLowerCase(Locale.ROOT)).results().forEach(m -> known.add(m.group()));
        return NUMBER.matcher(answer.toLowerCase(Locale.ROOT)).results().allMatch(m -> known.contains(m.group()));
    }
}
