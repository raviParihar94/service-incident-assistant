package com.incidentassistant.matching;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Checks that a question is about the same thing as a known problem. "gate pass not generated" and "irn not
 * generated" look
 * alike, but only one of them is about the IRN.
 */
final class QuestionSubject {
    /** Words that say nothing about the subject. */
    private static final Set<String> FILLERS = Set.copyOf(List.of("""
        a an the is are am was were be been do does did has have had i we me my our you your he she it its this
        that these there
        in on of to for from at by with and or but as after before since when while now today yesterday morning
        again still also
        please pls sir madam hi hello help need want get gets getting got come comes coming came happen happening
        not no cannot cant can unable dont doesnt didnt me
        work works working worked fail fails failed failing say says button
        error problem issue system software app application page screen""".split("\\s+")));

    private static final int SAME_START = 4;
    private static final double SAME_START_SHARE = 0.55;

    private QuestionSubject() {}

    /**
     * Every subject word of the question must belong to the problem, and one whole phrase of the problem must be
     * in the question.
     */
    static boolean fits(String question, List<String> phrases, List<String> screens) {
        List<String> asked = subjectWords(question);
        List<String> known = Stream.concat(phrases.stream(), screens.stream())
                .flatMap(p -> subjectWords(p).stream())
                .distinct()
                .toList();
        return asked.stream().allMatch(word -> containsLike(known, word))
                && phrases.stream()
                        .map(QuestionSubject::subjectWords)
                        .anyMatch(phrase ->
                                !phrase.isEmpty() && phrase.stream().allMatch(word -> containsLike(asked, word)));
    }

    private static List<String> subjectWords(String text) {
        return Stream.of(text.toLowerCase().replace("'", "").split("[^a-z0-9-]+"))
                .filter(word -> word.length() > 1 && !FILLERS.contains(word))
                .toList();
    }

    private static boolean containsLike(List<String> words, String word) {
        return words.stream().anyMatch(other -> alike(word, other));
    }

    /** Same word, another form of it (print, printing) or a typing mistake (genrate). */
    private static boolean alike(String a, String b) {
        int longest = Math.max(a.length(), b.length());
        int start = commonStart(a, b);
        if (start >= SAME_START && start >= longest * SAME_START_SHARE) return true;
        return edits(a, b) <= allowedEdits(Math.min(a.length(), b.length()));
    }

    /** Short words have no room for mistakes: one letter turns "part" into "cart". */
    private static int allowedEdits(int length) {
        if (length < 5) return 0;
        return length < 7 ? 1 : 2;
    }

    private static int commonStart(String a, String b) {
        int i = 0;
        while (i < a.length() && i < b.length() && a.charAt(i) == b.charAt(i)) i++;
        return i;
    }

    /** Levenshtein distance. */
    private static int edits(String a, String b) {
        int[] row = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) row[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int diagonal = row[0];
            row[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int above = row[j];
                int change = a.charAt(i - 1) == b.charAt(j - 1) ? diagonal : diagonal + 1;
                row[j] = Math.min(change, Math.min(above, row[j - 1]) + 1);
                diagonal = above;
            }
        }
        return row[b.length()];
    }
}
