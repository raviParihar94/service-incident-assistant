package com.incidentassistant.quality;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

/** The AI is off here, so this measures word search only. The Accuracy page measures with AI. */
class AccuracyApiTest extends ApiTest {
    private static final String URL = "/api/admin/accuracy";

    @Test
    void dealerCannotSeeOrRunAccuracy() {
        assertThat(call("dealer", HttpMethod.GET, URL, null).status()).isEqualTo(403);
        assertThat(call("dealer", HttpMethod.POST, URL, null).status()).isEqualTo(403);
    }

    @Test
    void runIsMeasuredOnCheckQuestionsAndSaved() {
        var run = call("team", HttpMethod.POST, URL, null).body();
        assertThat(run.get("total").asInt()).isEqualTo(32);
        assertThat(run.get("correct").asInt()
                        + run.get("offered").asInt()
                        + run.get("missed").asInt()
                        + run.get("wrong").asInt())
                .isEqualTo(32);
        assertThat(run.get("answers")).hasSize(32);
        assertThat(run.get("aiUsed").asBoolean()).isFalse();
        assertThat(run.get("relevance").asInt()).isBetween(1, 100);
        assertThat(run.get("answerRelevance").asInt())
                .isBetween(1, run.get("accuracy").asInt());
        assertThat(run.get("answers").get(0).get("answerRelevance").isNumber()).isTrue();
        var page = call("approver", HttpMethod.GET, URL, null).body();
        assertThat(page.get("latest").get("accuracy")).isEqualTo(run.get("accuracy"));
        assertThat(page.get("history").size()).isPositive();
    }

    @Test
    void aCheckSavedBeforeTheTriadCanStillBeOpened() {
        jdbc.sql("insert into accuracy_runs(accuracy, report, run_by) values (84, cast(:r as jsonb), 'old')")
                .param(
                        "r",
                        "{\"accuracy\":84,\"relevance\":78,\"total\":1,\"correct\":1,\"offered\":0,\"missed\":0,"
                                + "\"wrong\":0,\"aiUsed\":true,\"answers\":["
                                + "{\"question\":\"a\",\"expected\":\"b\",\"answered\":[\"b\"],\"outcome\":\"CORRECT\","
                                + "\"relevance\":80}]}")
                .update();
        var page = call("team", HttpMethod.GET, URL, null);
        jdbc.sql("delete from accuracy_runs where run_by = 'old'").update();
        assertThat(page.status()).isEqualTo(200);
        assertThat(page.body().get("latest").get("answerRelevance").isNull()).isTrue();
    }

    @Test
    void stepsInRealChatsAreComparedWithTheApprovedFix() {
        Reply r = press("dealer", ask("dealer", "irn not generated"), "Create invoice");
        var live = call("team", HttpMethod.GET, URL, null).body().get("live");
        assertThat(live.get("stepsChecked").asInt())
                .isPositive()
                .isEqualTo(live.get("stepsGrounded").asInt());
        jdbc.sql("update messages set payload = jsonb_set(payload, '{step,instruction}', '\"Invented "
                        + "step\"') where payload->>'kind' = 'STEP' and conversation_id = ?::uuid")
                .param(r.id())
                .update();
        live = call("team", HttpMethod.GET, URL, null).body().get("live");
        assertThat(live.get("stepsChecked").asInt())
                .isEqualTo(live.get("stepsGrounded").asInt() + 1);
    }

    @Test
    void realChatsAreCountedWithFeedback() {
        Reply r = press("dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "Processed");
        press("dealer", press("dealer", r, "Yes, it worked"), "Yes, useful");
        var live = call("team", HttpMethod.GET, URL, null).body().get("live");
        assertThat(live.get("chats").asInt()).isPositive();
        assertThat(live.get("solved").asInt()).isPositive();
        assertThat(live.get("useful").asInt()).isPositive();
    }
}
