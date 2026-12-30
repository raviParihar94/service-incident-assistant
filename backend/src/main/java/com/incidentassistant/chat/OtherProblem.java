package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.matching.MatchResult;
import com.incidentassistant.matching.ProblemMatcher;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** Notices that the user typed another problem while a fix is running. */
@Component
class OtherProblem {
    /** Text typed in the middle of a question counts as a new problem when it matches at least this much. */
    private static final double NEW_PROBLEM = 0.6;

    private static final List<Button> LEAVE_OR_CONTINUE =
            List.of(new Button("Yes, new problem", "new:yes"), new Button("No, continue", "new:no"));

    private final ConversationRepository conversations;
    private final ProblemMatcher matcher;
    private final ProblemFinder finder;

    OtherProblem(ConversationRepository conversations, ProblemMatcher matcher, ProblemFinder finder) {
        this.conversations = conversations;
        this.matcher = matcher;
        this.finder = finder;
    }

    /**
     * A problem with a fix starts at once. For one without a fix the bot asks first, because the running steps would be
     * lost. False if the text is not clearly another problem. Then nothing happens.
     */
    boolean starts(Conversation c, String text) {
        return switch (matcher.match(text, c.internal())) {
            case MatchResult.ErrorCode(Fix fix) -> startsWithFix(c, text, fix.problem());
            case MatchResult.Clear(String problem) -> startsWithFix(c, text, problem);
            case MatchResult.NoFix(long categoryId, String type) -> asksToLeave(c, text, categoryId, type);
            case MatchResult.Choices _, MatchResult.Unknown _ -> false;
        };
    }

    /** Weaker than starts: the text may be a new problem, but it can still need a question. */
    boolean isLikely(Conversation c, String text) {
        String running = c.state == State.GUIDING ? c.problem : null; // repeating it must not start the steps again
        return matcher.looksLikeNewProblem(text, running, c.internal(), NEW_PROBLEM);
    }

    /** before: the messages up to the question whether to leave. */
    void leaveOrContinue(Conversation c, boolean leave, List<Message> before) {
        if (leave) {
            finder.find(c, lastTyped(before));
            return;
        }
        List<Button> running = before.stream()
                .map(Message::buttons)
                .filter(buttons -> !buttons.isEmpty() && !buttons.equals(LEAVE_OR_CONTINUE))
                .toList()
                .getLast();
        conversations.add(
                c.id, Message.bot("OK, we continue with the current problem. Please select one of these.", running));
    }

    static String lastTyped(List<Message> messages) {
        return messages.stream().filter(Message::fromUser).toList().getLast().text();
    }

    private boolean startsWithFix(Conversation c, String text, String problem) {
        if (problem.equals(c.problem)) return false;
        conversations.add(c.id, Message.user(text));
        finder.find(c, text);
        return true;
    }

    private boolean asksToLeave(Conversation c, String text, long categoryId, String type) {
        if (Objects.equals(categoryId, c.categoryId)) return false;
        conversations.add(c.id, Message.user(text));
        String question = "This looks like a new problem (" + type + "). Do you want to leave the current one?";
        conversations.add(c.id, Message.bot(question, LEAVE_OR_CONTINUE));
        return true;
    }
}
