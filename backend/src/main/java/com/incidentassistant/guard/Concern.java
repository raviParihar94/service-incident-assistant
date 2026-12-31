package com.incidentassistant.guard;

import com.incidentassistant.rules.Rules;
import com.incidentassistant.rules.SafetyRules;
import java.util.function.Function;

/** Messages that the bot must not treat as a software problem. The most urgent one first. */
public enum Concern {
    DANGER(rules -> rules.danger().answer()),
    SECRET(rules -> rules.secret().answer()),
    PRIVATE_DATA(rules -> rules.privateData().answer()),
    TAX(rules -> rules.tax().answer()),
    INSULT(rules -> rules.insult().answer());

    private final Function<SafetyRules, String> answer;

    Concern(Function<SafetyRules, String> answer) {
        this.answer = answer;
    }

    /** What the bot says instead of looking for a problem. */
    public String reply() {
        return answer.apply(Rules.get().safety());
    }
}
