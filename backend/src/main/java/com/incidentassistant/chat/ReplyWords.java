package com.incidentassistant.chat;

import java.util.Set;
import java.util.regex.Pattern;

/** The words of typed replies, grouped by what they say. */
final class ReplyWords {
    static final Set<String> FILLERS = words("""
            a an the i we me my our you it its is are am be been has have had this that these to of for
            from with in on at and so please pls kindly sir madam now all everything just can could want
            need like some one thanks thank very much got get number""");
    static final Set<String> SUPPORT_TEAM =
            words("support agent human person someone somebody engineer executive expert helpdesk ticket");
    static final Set<String> ASKS_FOR_SUPPORT =
            words("talk speak call connect contact give make raise create send transfer help team number write");
    static final Set<String> EARLIER = words("back previous");
    static final Set<String> MOVES = words("""
            go going take show see return step steps screen question last before button option answer press
            pressed select selected wrong mistake by again""");
    static final Pattern EARLIER_STEP =
            Pattern.compile("\\b(last|before) (step|screen|question)\\b|\\bwrong (button|option|answer|step)\\b");

    static final Set<String> YES = words("yes yeah yep ya");
    static final Set<String> NO = words("no nope");
    static final Set<String> NOT = words("""
            no not nothing never dont doesnt didnt isnt wasnt hasnt havent cant cannot couldnt wont unable""");
    static final Set<String> WORKS = words("""
            work works working worked come comes coming came showing shown visible there appearing solved
            resolved fixed correct correctly proper properly success successful successfully""");
    /**
     * Good news only if the running problem is about it. "Closed now" solves "job card not closing", but not a missing
     * IRN.
     */
    static final Set<String> WORK_DONE = words("generated generating printed printing closed saved updated received");
    /** Good news only together with another word: "ok" alone can also mean "I will do it". */
    static final Set<String> WORKS_MAYBE = words("ok okay fine good done ready");

    static final Set<String> CONFIRMS = words("it is now all everything yes ya");
    /** These say something about the result only after a "not". */
    static final Set<String> AFTER_NOT = words("""
            change changed happen happening happened able see show print generate close save solve resolve
            fix open update appear getting""");

    static final Set<String> TROUBLE =
            words("same error errors problem problems issue issues fail fails failed failing stuck pending");
    static final Set<String> STILL = words("still same");
    static final Set<String> NOT_ABOUT_THE_RESULT = words("""
            if will would maybe was were yesterday sometimes wait how why where understand know sure find
            another other new different""");

    private static final String PROBLEM = "(error|problem|issue)s?";
    static final Pattern TROUBLE_IS_OVER = Pattern.compile("\\b" + PROBLEM
            + "( is| are| has| been| got| message| now)* (gone|solved|resolved|fixed|removed"
            + "|cleared|over|finish|finished"
            + "|not coming|not showing|not there)\\b"
            + "|\\bnow no (more )?" + PROBLEM + "\\b"
            + "|\\bno (more )?" + PROBLEM + " now\\b"
            + "|\\bwithout (any )?" + PROBLEM + "\\b"
            + "|\\bi can see\\b");
    static final Pattern STILL_BUSY = Pattern.compile("\\bworking on\\b");
    static final Pattern NOT_SAME = Pattern.compile("\\bnot (the )?same\\b");
    /** "No problem" can be politeness, so it is not clear. */
    static final Pattern ONLY_NO_PROBLEM = Pattern.compile("no (error|problem|issue|idea)s?( .*)?");

    private ReplyWords() {}

    static Set<String> words(String text) {
        return Set.of(text.strip().split("\\s+"));
    }
}
