package com.incidentassistant.text;

import com.incidentassistant.rules.ClosingNoteRules;
import com.incidentassistant.rules.Rules;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Tells whether a closing note says what was done. "Issue is resolved hence closing ticket" says nothing.
 * The words people use for closing a ticket are taken away. What is left has to be more than a name.
 */
public final class SolutionNote {
    private static final ClosingNoteRules RULES = Rules.get().closingNotes();

    private SolutionNote() {}

    public static boolean saysHow(String note) {
        if (note == null) return false;
        List<String> left = Stream.of(note.toLowerCase(Locale.ROOT)
                        .replaceAll("\\[[a-z]+]", " ")
                        .split("[^\\p{L}\\p{N}/]+"))
                .filter(word -> word.length() > 1
                        && word.matches(".*\\p{L}.*")
                        && !word.matches("[a-z]{2,4}\\d+")
                        && !RULES.closingTalk().contains(word))
                .distinct()
                .toList();
        return left.size() > 1 || left.stream().anyMatch(RULES.completeActions()::contains);
    }

    /** The note itself, or null when it says nothing. */
    public static String usefulOrNull(String note) {
        return saysHow(note) ? note.strip() : null;
    }
}
