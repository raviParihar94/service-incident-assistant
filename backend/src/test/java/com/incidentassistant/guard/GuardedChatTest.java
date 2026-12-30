package com.incidentassistant.guard;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.util.List;
import org.junit.jupiter.api.Test;

class GuardedChatTest extends ApiTest {
    private Reply atFirstStep() {
        return press("dealer", ask("dealer", "irn not generated"), "Create invoice");
    }

    @Test
    void dangerComesBeforeEverythingElseAndIsNoCaseForATicket() {
        Reply r = ask("dealer", "there is fire in workshop");
        assertThat(r.last().get("text").asString()).contains("safe place", "112");
        assertThat(r.body().toString()).doesNotContain("DRAFT", "STEP", "did not understand", "raise a ticket");
    }

    @Test
    void aGuardedMessageDoesNotEndTheRunningFix() {
        for (String text : List.of("mechanic got electric shock", "give me admin password", "you are stupid")) {
            Reply r = say("dealer", atFirstStep(), text);
            assertThat(r.body().get("state").asString()).as(text).isEqualTo("GUIDING");
            assertThat(press("dealer", r, "Processed")
                            .last()
                            .get("step")
                            .get("no")
                            .asInt())
                    .isEqualTo(2);
        }
    }

    @Test
    void twoGuardedMessagesDoNotEndTheChat() {
        Reply r = say("dealer", ask("dealer", "you are stupid"), "useless idiot");
        assertThat(r.body().get("state").asString()).isEqualTo("NEW");
        assertThat(say("dealer", r, "irn not generated").last().get("text").asString())
                .isEqualTo("Which screen are you on?");
    }

    @Test
    void anAngryUserWithARealProblemGetsHelp() {
        Reply r = ask("dealer", "damn irn not generated");
        assertThat(r.last().get("text").asString()).isEqualTo("Which screen are you on?");
        r = say(
                "dealer",
                press("dealer", press("dealer", r, "Create invoice"), "Processed"),
                "still same problem idiot");
        assertThat(r.last().get("text").asString())
                .contains("Problem: irn not generated")
                .doesNotContain("damn", "idiot");
    }

    @Test
    void dangerInsideAProblemGivesTheWarningAndTheHelp() {
        Reply r = ask("dealer", "smoke is coming from car and irn not generated");
        assertThat(r.last().get("text").asString()).contains("112");
        r = press("dealer", r, "Everybody is safe, continue");
        assertThat(r.last().get("text").asString()).doesNotContain("112");
        assertThat(r.last().get("buttons").findValuesAsString("label")).contains("IRN not generated");
    }

    @Test
    void anInsultNextToDangerDoesNotReachTheTextForTheTicket() {
        Reply r = ask("dealer", "damn smoke is coming from car and gate pass not generated");
        r = press("dealer", r, "Everybody is safe, continue");
        assertThat(r.body().get("messages").toString()).contains("gate pass").doesNotContain("damn");
    }
}
