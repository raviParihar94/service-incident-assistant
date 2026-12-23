package com.incidentassistant.quality;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

/** Yahan AI band hai, isliye ye sirf shabdon wali search ka naap hai. AI ke saath ka naap Accuracy screen par hai. */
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
        assertThat(run.get("correct").asInt() + run.get("offered").asInt() + run.get("missed").asInt() + run.get("wrong").asInt()).isEqualTo(32);
        assertThat(run.get("answers")).hasSize(32);
        assertThat(run.get("aiUsed").asBoolean()).isFalse();
        var page = call("approver", HttpMethod.GET, URL, null).body();
        assertThat(page.get("latest").get("accuracy")).isEqualTo(run.get("accuracy"));
        assertThat(page.get("history").size()).isPositive();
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
