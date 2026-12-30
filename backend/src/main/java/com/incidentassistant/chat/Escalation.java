package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Ends a chat that could not solve the problem. The bot never raises a ticket: it asks the user to do it, and offers a
 * text for it, so that nothing has to be typed again.
 */
@Component
class Escalation {
    private static final String RAISE_A_TICKET = " Please raise a ticket with the support team."
            + " Nothing has been sent. You can use the text under this chat for your ticket.";
    private static final String DEFAULT_CHECKLIST = "Screen name, error screenshot";

    private final ConversationRepository conversations;
    private final CurrentFix currentFix;

    Escalation(ConversationRepository conversations, CurrentFix currentFix) {
        this.conversations = conversations;
        this.currentFix = currentFix;
    }

    void escalate(Conversation c) {
        escalate(c, "Sorry, I could not solve this.");
    }

    void escalate(Conversation c, String reason) {
        escalate(c, reason, null);
    }

    /**
     * reason: why the chat ends. The advice to raise a ticket always follows. knownType: used in the text when the type
     * is known but there is no fix.
     */
    void escalate(Conversation c, String reason, String knownType) {
        conversations.add(c.id, Message.bot(reason + RAISE_A_TICKET));
        conversations.add(c.id, Message.draft(textForTicket(c, currentFix.of(c), knownType)));
        c.state = State.ESCALATED;
    }

    private static String textForTicket(Conversation c, Optional<Fix> fix, String knownType) {
        List<String> lines = new ArrayList<>(List.of("Problem: " + c.problemText));
        if (knownType != null) lines.add("Type: " + knownType);
        fix.ifPresent(f -> {
            lines.add("Type: " + f.type());
            lines.add("Screen: " + (c.screenSure ? f.screen() : "not sure"));
        });
        lines.add("Steps already tried:");
        if (c.tried.isEmpty()) lines.add("None");
        for (int i = 0; i < c.tried.size(); i++) lines.add((i + 1) + ". " + c.tried.get(i));
        lines.add("Please add: "
                + fix.map(Fix::checklist).filter(x -> !x.isBlank()).orElse(DEFAULT_CHECKLIST));
        return String.join("\n", lines);
    }
}
