package com.incidentassistant.text;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Tells whether a closing note says what was done. "Issue is resolved hence closing ticket" says nothing.
 * The words people use for closing a ticket are taken away. What is left has to be more than a name.
 */
public final class SolutionNote {
    /** Words about closing a ticket, not about the work. */
    private static final Set<String> CLOSING_TALK = Set.copyOf(List.of("""
        issue issues problem incident ticket case request query complaint call calls
        resolved resolve solved solve fixed fix closed close closing completed complete done sorted rectified
        attended successfully
        a an the is are was were has have had been be it its this that these i we he she they our their my your
        as per by to from with of for on in at over so hence thus therefore now and or but no not any none
        user users customer client dealer party team support side end
        confirmed confirmation confirm informed inform told said called phone telephonic mail mailed email response
        working works work fine ok okay good properly correctly proper all well checked check verified tested found
        further action required needed necessary please kindly thanks thank you regards hi hello dear sir madam
        na nil n/a same above discussed discussion""".split("\\s+")));
    /** One of these is enough on its own: "Restarted." */
    private static final Set<String> COMPLETE_ACTIONS = Set.of(
            "restarted",
            "restart",
            "rebooted",
            "reboot",
            "reinstalled",
            "refreshed",
            "reset",
            "unlocked",
            "reconnected");

    private SolutionNote() {}

    public static boolean saysHow(String note) {
        if (note == null) return false;
        List<String> left = Stream.of(note.toLowerCase(Locale.ROOT)
                        .replaceAll("\\[[a-z]+]", " ")
                        .split("[^\\p{L}\\p{N}/]+"))
                .filter(word -> word.length() > 1
                        && word.matches(".*\\p{L}.*")
                        && !word.matches("[a-z]{2,4}\\d+")
                        && !CLOSING_TALK.contains(word))
                .distinct()
                .toList();
        return left.size() > 1 || left.stream().anyMatch(COMPLETE_ACTIONS::contains);
    }

    /** The note itself, or null when it says nothing. */
    public static String usefulOrNull(String note) {
        return saysHow(note) ? note.strip() : null;
    }
}
