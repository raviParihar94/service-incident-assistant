package com.incidentassistant.chat;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentassistant.incident.Past;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
record Message(String role, String kind, String text, List<Button> buttons, StepView step, Past past) {
    static Message user(String text) {
        return new Message("USER", "TEXT", text, List.of(), null, null);
    }

    static Message bot(String text, Button... buttons) {
        return bot(text, List.of(buttons));
    }

    static Message bot(String text, List<Button> buttons) {
        return new Message("BOT", "TEXT", text, buttons, null, null);
    }

    static Message step(StepView step, List<Button> buttons) {
        return new Message("BOT", "STEP", null, buttons, step, null);
    }

    static Message past(Past past) {
        return new Message("BOT", "PAST", null, List.of(), null, past);
    }

    static Message explanation(String text, List<Button> buttons) {
        return new Message("BOT", "EXPLAIN", text, buttons, null, null);
    }

    static Message ai(String text, List<Button> buttons) {
        return new Message("BOT", "AI", text, buttons, null, null);
    }

    static Message draft(String text) {
        return new Message("BOT", "DRAFT", text, List.of(), null, null);
    }

    boolean isExplanation() {
        return kind.equals("EXPLAIN");
    }

    boolean fromUser() {
        return role.equals("USER");
    }
}
