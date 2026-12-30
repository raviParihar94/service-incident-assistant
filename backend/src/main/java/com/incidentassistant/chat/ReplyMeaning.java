package com.incidentassistant.chat;

import com.incidentassistant.rules.ReplyRules;
import com.incidentassistant.rules.Rules;

/**
 * What a typed reply in broken English means. A wrong "solved" closes the chat while the problem is still there, so a
 * reply counts as solved only when every word of it is known. In doubt it is UNCLEAR and the bot asks again.
 */
enum ReplyMeaning {
    SOLVED,
    NOT_SOLVED,
    SUPPORT,
    BACK,
    UNCLEAR;

    private static final ReplyRules RULES = Rules.get().replies();

    /** goodNews: words that are expected in good news, such as "irn" while the user waits for one. */
    static ReplyMeaning of(String text, String goodNews) {
        TypedReply reply = TypedReply.of(text);
        if (reply.asksForSupport()) return SUPPORT;
        if (reply.asksForEarlierStep()) return BACK;
        if (reply.isEmpty() || text.contains("?")) return UNCLEAR;
        if (reply.saysSolved(goodNews)) return SOLVED;
        return reply.saysNotSolved(goodNews) ? NOT_SOLVED : UNCLEAR;
    }

    /**
     * True if the reply has a word that belongs neither to an answer nor to the running problem or step (about). It can
     * be a new problem.
     */
    static boolean namesSomethingElse(String text, String about) {
        return !TypedReply.of(text)
                .onlyFrom(
                        RULES.fillers(),
                        RULES.supportTeam(),
                        RULES.asksForSupport(),
                        RULES.earlier(),
                        RULES.moves(),
                        RULES.agree(),
                        RULES.not(),
                        RULES.works(),
                        RULES.workDone(),
                        RULES.worksMaybe(),
                        RULES.afterNot(),
                        RULES.trouble(),
                        RULES.notAboutTheResult(),
                        RULES.again(),
                        TypedReply.of(about).words()::contains);
    }
}
