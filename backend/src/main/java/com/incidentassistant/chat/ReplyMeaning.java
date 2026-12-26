package com.incidentassistant.chat;

import java.util.Set;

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

    private static final Set<String> AGAIN = Set.of("still", "again");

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
                        ReplyWords.FILLERS,
                        ReplyWords.SUPPORT_TEAM,
                        ReplyWords.ASKS_FOR_SUPPORT,
                        ReplyWords.EARLIER,
                        ReplyWords.MOVES,
                        ReplyWords.YES,
                        ReplyWords.NOT,
                        ReplyWords.WORKS,
                        ReplyWords.WORK_DONE,
                        ReplyWords.WORKS_MAYBE,
                        ReplyWords.AFTER_NOT,
                        ReplyWords.TROUBLE,
                        ReplyWords.NOT_ABOUT_THE_RESULT,
                        AGAIN,
                        Set.copyOf(TypedReply.of(about).words()));
    }
}
