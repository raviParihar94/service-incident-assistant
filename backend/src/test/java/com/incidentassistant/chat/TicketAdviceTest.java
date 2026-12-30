package com.incidentassistant.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** The bot never raises a ticket. If it sounds as if it did, the user waits for help that nobody was asked for. */
class TicketAdviceTest extends ApiTest {
    private void assertOnlyAdvice(Reply r) {
        assertThat(r.body().get("state").asString()).isEqualTo("ESCALATED");
        assertThat(r.body().get("messages").toString())
                .contains("Please raise a ticket with the support team.", "Nothing has been sent")
                .doesNotContain("have written", "ticket was", "ticket has been");
    }

    @Test
    void afterTheLastStepTheUserIsAskedToRaiseTheTicket() {
        Reply r = press("dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "Processed");
        assertOnlyAdvice(press("dealer", r, "No, still same"));
    }

    @Test
    void theSameAdviceComesInEveryOtherCase() {
        Reply notUnderstood = say("dealer", ask("dealer", "asdf qwerty"), "zzz");
        Reply noneOfThese = press("dealer", ask("dealer", "bill not coming from system"), "None of these");
        Reply wantsSupport = say("dealer", ask("dealer", "irn not generated"), "i want talk support person");
        Stream.of(notUnderstood, noneOfThese, wantsSupport).forEach(this::assertOnlyAdvice);
    }

    @Test
    void withoutAProblemTheBotDoesNotPromiseATicket() {
        Reply r = ask("dealer", "i want talk support person");
        assertThat(r.last().get("text").asString())
                .contains("type your problem first", "raise a ticket")
                .doesNotContain("I will write");
    }
}
