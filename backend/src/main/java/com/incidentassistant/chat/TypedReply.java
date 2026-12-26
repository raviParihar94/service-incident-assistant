package com.incidentassistant.chat;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/** A typed reply as single words in lower case, and the questions that can be asked about it. */
record TypedReply(List<String> words) {
    private static final int SAME_START = 4;

    static TypedReply of(String text) {
        String[] words = text.toLowerCase(Locale.ROOT).replaceAll("['’]", "").split("[^\\p{L}\\p{N}]+");
        return new TypedReply(Stream.of(words).filter(word -> !word.isEmpty()).toList());
    }

    boolean isEmpty() {
        return words.isEmpty();
    }

    boolean asksForSupport() {
        return has(ReplyWords.SUPPORT_TEAM)
                && onlyFrom(ReplyWords.FILLERS, ReplyWords.SUPPORT_TEAM, ReplyWords.ASKS_FOR_SUPPORT);
    }

    boolean asksForEarlierStep() {
        boolean earlier = has(ReplyWords.EARLIER)
                || ReplyWords.EARLIER_STEP.matcher(line()).find();
        return earlier && onlyFrom(ReplyWords.FILLERS, ReplyWords.EARLIER, ReplyWords.MOVES);
    }

    /** goodNews: words that are expected when the problem is solved. Any other unknown word makes the reply unclear. */
    boolean saysSolved(String goodNews) {
        if (ReplyWords.STILL_BUSY.matcher(line()).find()) return false;
        boolean over = ReplyWords.TROUBLE_IS_OVER.matcher(line()).find();
        TypedReply rest = of(ReplyWords.TROUBLE_IS_OVER.matcher(line()).replaceAll(" "));
        if (rest.has(Set.of("i", "we"))) return false; // "i have done this step" is about the step
        Set<String> topic = Set.copyOf(of(goodNews).without(ReplyWords.TROUBLE));
        Set<String> done = rest.workDoneOn(topic);
        boolean goodNewsFound = over || !done.isEmpty() || rest.soundsGood();
        return goodNewsFound
                && !rest.has(ReplyWords.NOT)
                && rest.onlyFrom(
                        ReplyWords.FILLERS, ReplyWords.YES, ReplyWords.WORKS, ReplyWords.WORKS_MAYBE, done, topic);
    }

    boolean saysNotSolved(String goodNews) {
        if (has(ReplyWords.NOT_ABOUT_THE_RESULT) || isOnlyPolite()) return false;
        if (ReplyWords.NO.contains(words.getFirst()))
            return !new TypedReply(words.subList(1, words.size())).saysSolved(goodNews);
        return has(ReplyWords.NOT) ? deniesTheResult() : namesTrouble();
    }

    @SafeVarargs
    final boolean onlyFrom(Set<String>... known) {
        return words.stream().allMatch(word -> Stream.of(known).anyMatch(set -> set.contains(word)));
    }

    private boolean soundsGood() {
        return has(ReplyWords.YES) || has(ReplyWords.WORKS) || has(ReplyWords.WORKS_MAYBE) && has(ReplyWords.CONFIRMS);
    }

    /** "not working" and "still no irn", but not "not the same" or "not done", which are unclear. */
    private boolean deniesTheResult() {
        if (ReplyWords.NOT_SAME.matcher(line()).find() || words.equals(List.of("not", "done"))) return false;
        return namesAResult() || words.contains("still");
    }

    private boolean namesTrouble() {
        if (words.contains("what") && !has(ReplyWords.STILL)) return false;
        return has(ReplyWords.TROUBLE) || words.contains("still") && !namesAResult();
    }

    private boolean namesAResult() {
        return has(ReplyWords.WORKS)
                || has(ReplyWords.WORK_DONE)
                || has(ReplyWords.WORKS_MAYBE)
                || has(ReplyWords.AFTER_NOT);
    }

    private boolean isOnlyPolite() {
        return ReplyWords.ONLY_NO_PROBLEM.matcher(line()).matches() && !words.contains("still");
    }

    private Set<String> workDoneOn(Set<String> topic) {
        return Set.copyOf(words.stream()
                .filter(word -> ReplyWords.WORK_DONE.contains(word)
                        && topic.stream().anyMatch(other -> isSameWork(word, other)))
                .distinct()
                .toList());
    }

    /** "closed" and "closing" are about the same work. */
    private static boolean isSameWork(String a, String b) {
        return a.length() >= SAME_START && b.length() >= SAME_START && a.regionMatches(0, b, 0, SAME_START);
    }

    private boolean has(Set<String> any) {
        return words.stream().anyMatch(any::contains);
    }

    private List<String> without(Set<String> unwanted) {
        return words.stream().filter(word -> !unwanted.contains(word)).toList();
    }

    private String line() {
        return String.join(" ", words);
    }
}
