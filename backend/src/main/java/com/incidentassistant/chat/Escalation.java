package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Chat se theek na ho to support team ke liye ticket likhta hai, taaki user ko dobara type na karna pade. */
@Component
class Escalation {
    private static final String SORRY =
        "Sorry, this needs the support team. I have written the ticket for you, so you do not have to type it again.";
    private static final String DEFAULT_CHECKLIST = "Screen name, error screenshot";

    private final ConversationRepository conversations;
    private final CurrentFix currentFix;

    Escalation(ConversationRepository conversations, CurrentFix currentFix) {
        this.conversations = conversations;
        this.currentFix = currentFix;
    }

    void escalate(Conversation c) {
        escalate(c, SORRY);
    }

    void escalate(Conversation c, String reason) {
        conversations.add(c.id, Message.bot(reason));
        conversations.add(c.id, Message.draft(ticket(c, currentFix.of(c))));
        c.state = State.ESCALATED;
    }

    private static String ticket(Conversation c, Optional<Fix> fix) {
        List<String> lines = new ArrayList<>(List.of("Problem: " + c.problemText));
        fix.ifPresent(f -> {
            lines.add("Type: " + f.type());
            lines.add("Screen: " + (c.screenSure ? f.screen() : "not sure"));
        });
        lines.add("Steps already tried:");
        if (c.tried.isEmpty()) lines.add("None");
        for (int i = 0; i < c.tried.size(); i++) lines.add((i + 1) + ". " + c.tried.get(i));
        lines.add("Please add: " + fix.map(Fix::checklist).filter(x -> !x.isBlank()).orElse(DEFAULT_CHECKLIST));
        return String.join("\n", lines);
    }
}
