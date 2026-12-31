package com.incidentassistant.chat;

import com.incidentassistant.rules.ReplyRules;
import com.incidentassistant.rules.Rules;
import com.incidentassistant.rules.Words;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** A typed reply as single words in lower case, and the questions that can be asked about it. */
record TypedReply(List<String> words) {
    private static final ReplyRules RULES = Rules.get().replies();
    private static final int SAME_START = 4;

    static TypedReply of(String text) {
        String[] words = text.toLowerCase(Locale.ROOT).replaceAll("['’]", "").split("[^\\p{L}\\p{N}]+");
        return new TypedReply(Stream.of(words).filter(word -> !word.isEmpty()).toList());
    }

    boolean isEmpty() {
        return words.isEmpty();
    }

    boolean asksForSupport() {
        return has(RULES.supportTeam()) && onlyFrom(RULES.fillers(), RULES.supportTeam(), RULES.asksForSupport());
    }

    boolean asksForEarlierStep() {
        boolean earlier = has(RULES.earlier()) || RULES.earlierSentences().foundIn(line());
        return earlier && onlyFrom(RULES.fillers(), RULES.earlier(), RULES.moves());
    }

    /** goodNews: words that are expected when the problem is solved. Any other unknown word makes the reply unclear. */
    boolean saysSolved(String goodNews) {
        if (RULES.stillBusy().foundIn(line())) return false;
        boolean over = RULES.troubleIsOver().foundIn(line());
        TypedReply rest = of(RULES.troubleIsOver().removeFrom(line()));
        if (rest.has(Set.of("i", "we")::contains)) return false; // "i have done this step" is about the step
        Set<String> topic = Set.copyOf(of(goodNews).without(RULES.trouble()));
        Set<String> done = rest.workDoneOn(topic);
        boolean goodNewsFound = over || !done.isEmpty() || rest.soundsGood();
        return goodNewsFound
                && !rest.has(RULES.not())
                && rest.onlyFrom(
                        RULES.fillers(),
                        RULES.agree(),
                        RULES.works(),
                        RULES.worksMaybe(),
                        done::contains,
                        topic::contains);
    }

    boolean saysNotSolved(String goodNews) {
        if (has(RULES.notAboutTheResult()) || isOnlyPolite()) return false;
        if (RULES.refuse().contains(words.getFirst()))
            return !new TypedReply(words.subList(1, words.size())).saysSolved(goodNews);
        return has(RULES.not()) ? deniesTheResult() : namesTrouble();
    }

    @SafeVarargs
    final boolean onlyFrom(Predicate<String>... known) {
        return words.stream().allMatch(word -> Stream.of(known).anyMatch(list -> list.test(word)));
    }

    private boolean soundsGood() {
        return has(RULES.agree()) || has(RULES.works()) || has(RULES.worksMaybe()) && has(RULES.confirms());
    }

    /** "not working" and "still no irn", but not "not the same" or "not done", which are unclear. */
    private boolean deniesTheResult() {
        if (RULES.notSame().foundIn(line()) || words.equals(List.of("not", "done"))) return false;
        return namesAResult() || words.contains("still");
    }

    private boolean namesTrouble() {
        if (words.contains("what") && !has(RULES.still())) return false;
        return has(RULES.trouble()) || words.contains("still") && !namesAResult();
    }

    private boolean namesAResult() {
        return has(RULES.works()) || has(RULES.workDone()) || has(RULES.worksMaybe()) || has(RULES.afterNot());
    }

    private boolean isOnlyPolite() {
        return RULES.onlyPolite().startOf(line()) && !words.contains("still");
    }

    private Set<String> workDoneOn(Set<String> topic) {
        return Set.copyOf(words.stream()
                .filter(word ->
                        RULES.workDone().contains(word) && topic.stream().anyMatch(other -> isSameWork(word, other)))
                .distinct()
                .toList());
    }

    /** "closed" and "closing" are about the same work. */
    private static boolean isSameWork(String a, String b) {
        return a.length() >= SAME_START && b.length() >= SAME_START && a.regionMatches(0, b, 0, SAME_START);
    }

    private boolean has(Predicate<String> any) {
        return words.stream().anyMatch(any);
    }

    private List<String> without(Words unwanted) {
        return words.stream().filter(word -> !unwanted.contains(word)).toList();
    }

    private String line() {
        return String.join(" ", words);
    }
}
