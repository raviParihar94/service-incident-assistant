package com.incidentassistant.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * What a typed reply in broken English means. A wrong "solved" closes the chat while the problem is still there, so a reply
 * counts as solved only when every word of it is known. In doubt it is UNCLEAR and the bot asks again.
 */
enum ReplyMeaning {
    SOLVED,
    NOT_SOLVED,
    SUPPORT,
    BACK,
    UNCLEAR;

    private static final Set<String> FILLERS = words("""
        a an the i we me my our you it its is are am be been has have had this that these to of for from with in on at and so
        please pls kindly sir madam now all everything just can could want need like some one thanks thank very much got get number""");
    private static final Set<String> SUPPORT_TEAM =
            words("support agent human person someone somebody engineer executive expert helpdesk ticket");
    private static final Set<String> ASKS_FOR_IT =
            words("talk speak call connect contact give make raise create send transfer help team number write");
    private static final Set<String> EARLIER = words("back previous");
    private static final Set<String> MOVES = words("""
        go going take show see return step steps screen question last before button option answer press pressed select selected
        wrong mistake by again""");
    private static final Pattern EARLIER_STEP =
            Pattern.compile("\\b(last|before) (step|screen|question)\\b|\\bwrong (button|option|answer|step)\\b");

    private static final Set<String> YES = words("yes yeah yep ya");
    private static final Set<String> NO = words("no nope");
    private static final Set<String> NOT = words("""
        no not nothing never dont doesnt didnt isnt wasnt hasnt havent cant cannot couldnt wont unable""");
    private static final Set<String> WORKS = words("""
        work works working worked come comes coming came showing shown visible there appearing
        solved resolved fixed correct correctly proper properly success successful successfully""");
    /** Good news only if the running problem is about it. "Closed now" solves "job card not closing", but not a missing IRN. */
    private static final Set<String> WORK_DONE =
            words("generated generating printed printing closed saved updated received");

    private static final int SAME_START = 4;
    /** Good news only together with another word: "ok" alone can also mean "I will do it". */
    private static final Set<String> WORKS_MAYBE = words("ok okay fine good done ready");

    private static final Set<String> SAYS_SO = words("it is now all everything yes ya");
    /** These say something about the result only after a "not". */
    private static final Set<String> AFTER_NOT = words("""
        change changed happen happening happened able see show print generate close save solve resolve fix open update appear getting""");

    private static final Set<String> TROUBLE =
            words("same error errors problem problems issue issues fail fails failed failing stuck pending");
    private static final Set<String> NOT_ABOUT_THE_RESULT = words("""
        if will would maybe was were yesterday sometimes wait how why where understand know sure find another other new different""");
    private static final Pattern TROUBLE_IS_OVER = Pattern.compile(
            "\\b(error|problem|issue)s?( is| are| has| been| got| message| now)* (gone|solved|resolved|fixed|removed|cleared|over|finish|finished|not coming|not showing|not there)\\b"
                    + "|\\bnow no (more )?(error|problem|issue)s?\\b|\\bno (more )?(error|problem|issue)s? now\\b|\\bwithout (any )?(error|problem|issue)s?\\b"
                    + "|\\bi can see\\b");
    private static final Pattern STILL_BUSY = Pattern.compile("\\bworking on\\b");
    private static final Pattern NOT_SAME = Pattern.compile("\\bnot (the )?same\\b");
    private static final Pattern ONLY_NO_PROBLEM = Pattern.compile("no (error|problem|issue|idea)s?( .*)?");

    /** about: words that are expected in good news, such as "irn" while the user waits for one. */
    static ReplyMeaning of(String text, String about) {
        List<String> said = split(text);
        String line = String.join(" ", said);
        if (said.stream().anyMatch(SUPPORT_TEAM::contains) && onlyFrom(said, FILLERS, SUPPORT_TEAM, ASKS_FOR_IT))
            return SUPPORT;
        if ((said.stream().anyMatch(EARLIER::contains)
                        || EARLIER_STEP.matcher(line).find())
                && onlyFrom(said, FILLERS, EARLIER, MOVES)) return BACK;
        if (text.contains("?") || said.isEmpty()) return UNCLEAR;
        if (saysSolved(line, about)) return SOLVED;
        return saysNotSolved(said, line, about) ? NOT_SOLVED : UNCLEAR;
    }

    /** True if the reply has a word that belongs neither to an answer nor to the running problem or step (about). It can be a new problem. */
    static boolean namesSomethingElse(String text, String about) {
        return !onlyFrom(
                split(text),
                FILLERS,
                SUPPORT_TEAM,
                ASKS_FOR_IT,
                EARLIER,
                MOVES,
                YES,
                NOT,
                WORKS,
                WORK_DONE,
                WORKS_MAYBE,
                AFTER_NOT,
                TROUBLE,
                NOT_ABOUT_THE_RESULT,
                words("still again"),
                Set.copyOf(split(about)));
    }

    private static boolean saysSolved(String line, String about) {
        boolean over = TROUBLE_IS_OVER.matcher(line).find();
        List<String> said = split(TROUBLE_IS_OVER.matcher(line).replaceAll(" "));
        if (said.contains("i")
                || said.contains("we")
                || STILL_BUSY.matcher(line).find()) return false; // "i have done this step" is about the step
        boolean yes = said.stream().anyMatch(YES::contains);
        List<String> topic =
                split(about).stream().filter(word -> !TROUBLE.contains(word)).toList();
        List<String> done = said.stream()
                .filter(WORK_DONE::contains)
                .filter(word -> topic.stream().anyMatch(t -> sameWork(word, t)))
                .toList();
        boolean works = !done.isEmpty()
                || said.stream().anyMatch(WORKS::contains)
                || said.stream().anyMatch(WORKS_MAYBE::contains)
                        && said.stream().anyMatch(SAYS_SO::contains);
        return (over || yes || works)
                && onlyFrom(said, FILLERS, YES, WORKS, WORKS_MAYBE, Set.copyOf(done), Set.copyOf(topic))
                && said.stream().noneMatch(NOT::contains);
    }

    private static boolean saysNotSolved(List<String> said, String line, String about) {
        if (said.stream().anyMatch(NOT_ABOUT_THE_RESULT::contains)
                || ONLY_NO_PROBLEM.matcher(line).matches() && !line.contains("still")) return false;
        if (NO.contains(said.getFirst())) return !saysSolved(String.join(" ", said.subList(1, said.size())), about);
        boolean not = said.stream().anyMatch(NOT::contains);
        boolean result = Stream.of(WORKS, WORK_DONE, WORKS_MAYBE, AFTER_NOT)
                .anyMatch(set -> said.stream().anyMatch(set::contains));
        if (not)
            return !NOT_SAME.matcher(line).find()
                    && !said.equals(List.of("not", "done"))
                    && (result || said.contains("still"));
        if (said.contains("what") && !said.contains("same") && !said.contains("still")) return false;
        return said.stream().anyMatch(TROUBLE::contains) || said.contains("still") && !result;
    }

    /** "closed" and "closing" are about the same work. */
    private static boolean sameWork(String a, String b) {
        return a.length() >= SAME_START
                && b.length() >= SAME_START
                && a.substring(0, SAME_START).equals(b.substring(0, SAME_START));
    }

    @SafeVarargs
    private static boolean onlyFrom(List<String> said, Set<String>... known) {
        return said.stream().allMatch(word -> Stream.of(known).anyMatch(set -> set.contains(word)));
    }

    private static List<String> split(String text) {
        List<String> words = new ArrayList<>(
                List.of(text.toLowerCase(Locale.ROOT).replaceAll("['’]", "").split("[^\\p{L}\\p{N}]+")));
        words.removeIf(String::isEmpty);
        return words;
    }

    private static Set<String> words(String text) {
        return Set.of(text.strip().split("\\s+"));
    }
}
