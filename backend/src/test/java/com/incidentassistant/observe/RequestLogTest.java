package com.incidentassistant.observe;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.JsonNode;

class RequestLogTest extends ApiTest {
    private static final String URL = "/api/admin/requests";

    private JsonNode newest() {
        return call("team", HttpMethod.GET, URL, null).body().get("requests").get(0);
    }

    @Test
    void aTypedQuestionIsLoggedWithTheAnswerAndTheClosestIncidents() {
        Reply r = ask("dealer", "irn not generated");
        JsonNode logged = newest();
        assertThat(logged.get("question").asString()).isEqualTo("irn not generated");
        assertThat(logged.get("input").asString()).isEqualTo("TYPED");
        assertThat(logged.get("user").asString()).isEqualTo("dealer");
        assertThat(logged.get("conversationId").asString()).isEqualTo(r.id());
        assertThat(logged.get("answer").asString()).contains("Which screen are you on?");
        assertThat(logged.get("durationMs").asInt()).isNotNegative();
        JsonNode details = logged.get("details");
        assertThat(details.get("problem").asString()).isEqualTo("IRN not generated");
        assertThat(details.get("options").toString()).contains("Create invoice");
        assertThat(details.get("incidents")).hasSize(5);
        assertThat(details.get("incidents").get(0).get("similarity").asInt()).isEqualTo(100);
        assertThat(logged.get("aiCalls")).isEmpty();
    }

    @Test
    void aPressedButtonIsLoggedWithItsLabelAndTheNextStep() {
        press("dealer", ask("dealer", "irn not generated"), "Create invoice");
        assertThat(newest().get("input").asString()).isEqualTo("BUTTON");
        assertThat(newest().get("question").asString()).isEqualTo("Create invoice");
        assertThat(newest().get("answer").asString()).contains("e-invoice status", "What does it show?");
    }

    @Test
    void personalDataIsNotInTheLog() {
        ask("dealer", "irn not generated call 9000000000");
        assertThat(newest().toString()).contains("[PHONE]").doesNotContain("9000000000");
    }

    @Test
    void aFailedRequestIsLoggedToo() {
        Reply first = ask("dealer", "irn not generated");
        press("dealer", first, "Create invoice");
        assertThat(press("dealer", first, "Create invoice").status()).isEqualTo(409);
        assertThat(newest().get("error").asString()).isEqualTo("OutdatedActionException");
        assertThat(newest().get("conversationId").isNull()).isTrue();
    }

    @Test
    void olderRequestsComeInTheNextPage() {
        ask("dealer", "irn not generated");
        ask("dealer", "receipt not printing");
        long id = newest().get("id").asLong();
        JsonNode older =
                call("team", HttpMethod.GET, URL + "?before=" + id, null).body().get("requests");
        assertThat(older.get(0).get("question").asString()).isEqualTo("irn not generated");
    }

    @Test
    void summaryCountsRequestsAndUnclearAnswers() {
        JsonNode before = call("team", HttpMethod.GET, URL, null).body().get("summary");
        ask("dealer", "asdf qwerty");
        JsonNode after = call("team", HttpMethod.GET, URL, null).body().get("summary");
        assertThat(after.get("requests").asInt())
                .isEqualTo(before.get("requests").asInt() + 1);
        assertThat(after.get("notUnderstood").asInt())
                .isEqualTo(before.get("notUnderstood").asInt() + 1);
    }

    @Test
    void dealersCannotReadTheLog() {
        assertThat(call("dealer", HttpMethod.GET, URL, null).status()).isEqualTo(403);
    }

    @Test
    void theChatWorksWhenTheLogCannotBeWritten() {
        jdbc.sql("alter table request_log rename to request_log_away").update();
        try {
            assertThat(ask("dealer", "irn not generated").status()).isEqualTo(200);
            assertThat(call("dealer", HttpMethod.POST, "/api/conversations", Map.of())
                            .status())
                    .isEqualTo(200);
        } finally {
            jdbc.sql("alter table request_log_away rename to request_log").update();
        }
    }
}
