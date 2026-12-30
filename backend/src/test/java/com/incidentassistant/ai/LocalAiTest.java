package com.incidentassistant.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import com.incidentassistant.upload.Workbooks;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A small fake server stands in for Ollama, so the tests run the same on every computer. */
class LocalAiTest extends ApiTest {
    static final List<String> SEEN = Collections.synchronizedList(new ArrayList<>());
    static volatile String reply;
    static volatile boolean broken;
    static volatile Runnable duringReply;
    static final HttpServer OLLAMA = start();

    static HttpServer start() {
        try {
            var mapper = JsonMapper.shared();
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", x -> {
                String body = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                boolean fail =
                        broken; // decided on arrival, so a test can switch the AI back on without changing this answer
                SEEN.add(body);
                JsonNode in = mapper.readTree(body);
                Object out = answer(x.getRequestURI().getPath(), in);
                byte[] bytes = mapper.writeValueAsBytes(out);
                x.getResponseHeaders().add("Content-Type", "application/json");
                x.sendResponseHeaders(fail ? 500 : 200, bytes.length);
                x.getResponseBody().write(bytes);
                x.close();
            });
            server.setExecutor(java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor());
            server.start();
            return server;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static Object answer(String path, JsonNode in) {
        if (path.equals("/api/embed")) {
            List<float[]> vectors = new ArrayList<>();
            for (JsonNode t : in.get("input")) vectors.add(vector(t.asString().toLowerCase()));
            return java.util.Map.of("model", "fake", "embeddings", vectors, "prompt_eval_count", 7);
        }
        if (duringReply != null) duringReply.run();
        return java.util.Map.of(
                "prompt_eval_count",
                20,
                "eval_count",
                9,
                "model",
                "fake",
                "done",
                true,
                "message",
                java.util.Map.of("role", "assistant", "content", reply));
    }

    /** "cash paper" gets the same meaning as receipt. Everything else points another way. */
    static float[] vector(String text) {
        var v = new float[768];
        if (text.contains("faint hint")) { // 0.35 like the rare key
            v[5] = 0.35f;
            v[6] = 0.9367f;
            return v;
        }
        if (text.contains("rare key")) {
            v[5] = 1;
            return v;
        }
        if (text.contains("calendar entry")) { // near an appointment, but not sure
            v[3] = 0.6f;
            v[4] = 0.8f;
            return v;
        }
        v[
                text.contains("appointment")
                        ? 3
                        : text.contains("receipt") && !text.contains("stock") || text.contains("cash paper")
                                ? 0
                                : text.contains("query: ") ? 1 : 2] = 1;
        return v;
    }

    @DynamicPropertySource
    static void ai(DynamicPropertyRegistry r) {
        r.add("app.ai.enabled", () -> true);
        r.add("app.ai.url", () -> "http://127.0.0.1:" + OLLAMA.getAddress().getPort());
        r.add("app.ai.simple-words", () -> true);
        r.add("app.ai.retry-after", () -> "0s");
    }

    @BeforeEach
    void reset() {
        SEEN.clear();
        broken = false;
        duringReply = null;
        reply = "Open the bill and read the status.";
    }

    Reply explain(Reply chat) {
        return call("dealer", HttpMethod.POST, "/api/conversations/" + chat.id() + "/simple-words", null);
    }

    Reply explained() {
        return press("dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "Explain more");
    }

    @Test
    void differentWordsWithSameMeaningAreOfferedButNotDecided() {
        Reply r = ask("dealer", "cash paper vanished");
        assertThat(r.body().get("state").asString()).isEqualTo("CHOOSING");
        assertThat(r.last().get("buttons").get(0).get("label").asString()).isEqualTo("Receipt not printing");
    }

    @Test
    void unrelatedTextIsStillNotUnderstood() {
        assertThat(ask("dealer", "qwxz vvkk").last().get("text").asString()).contains("did not understand");
    }

    @Test
    void fewCommonLettersAreNotEnoughWhenAiFindsNoMeaning() {
        assertThat(ask("dealer", "what is the weather today").last().get("text").asString())
                .contains("did not understand");
    }

    @Test
    void knownTypeWithoutFixGetsTicketAndIncidentsOfThatTypeInsteadOfWrongOptions() throws InterruptedException {
        waitForTicketVectors();
        Reply r = ask("dealer", "appointment slot vanished");
        assertThat(r.body().get("state").asString()).isEqualTo("ESCALATED");
        assertThat(r.body().get("messages").toString())
                .contains("no approved fix for this yet")
                .contains("Type: Appointment");
        assertThat(r.body().get("matches"))
                .isNotEmpty()
                .allMatch(m -> m.get("type").asString().equals("Appointment"));
    }

    @Test
    void aTypeWithoutAFixIsOfferedWhenItIsNotSure() throws InterruptedException {
        waitForTicketVectors();
        Reply r = ask("dealer", "calendar entry vanished");
        assertThat(r.body().get("state").asString()).isEqualTo("CHOOSING");
        assertThat(r.last().get("buttons").findValuesAsString("label")).containsExactly("Appointment", "None of these");
        r = say("dealer", r, "appointment");
        assertThat(r.body().get("state").asString()).isEqualTo("ESCALATED");
        assertThat(r.body().get("messages").toString())
                .contains("no approved fix for this yet")
                .contains("Type: Appointment", "Problem: calendar entry vanished");
        assertThat(r.body().get("matches"))
                .isNotEmpty()
                .allMatch(m -> m.get("type").asString().equals("Appointment"));
    }

    @Test
    void anotherProblemWithoutAFixIsStartedOnlyAfterAsking() throws InterruptedException {
        waitForTicketVectors();
        Reply step = press("dealer", ask("dealer", "irn not generated"), "Create invoice");
        Reply asked = say("dealer", step, "appointment slot vanished");
        assertThat(asked.last().get("text").asString()).contains("new problem (Appointment)");
        Reply stayed = press("dealer", asked, "No, continue");
        assertThat(press("dealer", stayed, "Processed")
                        .last()
                        .get("step")
                        .get("no")
                        .asInt())
                .isEqualTo(2);
        Reply left = say("dealer", say("dealer", stayed, "appointment slot vanished"), "yes");
        assertThat(left.body().get("state").asString()).isEqualTo("ESCALATED");
        assertThat(left.last().get("text").asString())
                .contains("Problem: appointment slot vanished", "Type: Appointment")
                .doesNotContain("Processed");
    }

    @Test
    void similarIncidentsAreOrderedByMeaningWhenTheWordsDiffer() throws InterruptedException {
        waitForTicketVectors();
        var closest = ask("dealer", "cash paper vanished").body().get("matches");
        assertThat(closest.size()).isPositive();
        assertThat(closest.get(0).get("type").asString()).isEqualTo("Payment / receipt");
        assertThat(closest.get(0).get("similarity").asInt()).isEqualTo(100);
    }

    @Test
    void aRightIncidentIsShownAlsoWhenItIsOnlyALittleAlike() throws InterruptedException {
        byte[] file = Workbooks.of(
                Workbooks.HEADINGS,
                List.of("UP-AI", "Rare key is lost", "Reports", "Closed", "2026-12-01", "Used the rare key."));
        try {
            assertThat(upload("approver", "/api/admin/incidents?source=SYNTHETIC", file)
                            .status())
                    .isEqualTo(200);
            waitForTicketVectors();
            var closest = ask("dealer", "faint hint").body().get("matches");
            assertThat(closest.size()).isEqualTo(1);
            assertThat(closest.get(0).get("similarity").asInt()).isEqualTo(35);
        } finally {
            jdbc.sql("delete from tickets where ticket_no = 'UP-AI'").update();
        }
    }

    /** The title says nothing about it, only the solution does. */
    @Test
    void anIncidentIsFoundByItsSolution() throws InterruptedException {
        byte[] file = Workbooks.of(
                Workbooks.HEADINGS,
                List.of("UP-AI", "Screen does not open", "Reports", "Closed", "2026-12-01", "Used the rare key."));
        try {
            assertThat(upload("approver", "/api/admin/incidents?source=SYNTHETIC", file)
                            .status())
                    .isEqualTo(200);
            waitForTicketVectors();
            var closest = ask("dealer", "rare key vanished").body().get("matches");
            assertThat(closest.size()).isEqualTo(1);
            assertThat(closest.get(0).get("ticketNo").asString()).isEqualTo("UP-AI");
        } finally {
            jdbc.sql("delete from tickets where ticket_no = 'UP-AI'").update();
        }
    }

    @Test
    void uploadedIncidentsReachMeaningSearchWithoutRestart() throws InterruptedException {
        waitForTicketVectors();
        byte[] file = Workbooks.of(
                Workbooks.HEADINGS,
                List.of("UP-AI", "Calendar slot missing", "Appointment", "Closed", "2026-12-01", "Refreshed it."));
        try {
            assertThat(upload("approver", "/api/admin/incidents?source=SYNTHETIC", file)
                            .status())
                    .isEqualTo(200);
            waitForTicketVectors();
        } finally {
            jdbc.sql("delete from tickets where ticket_no = 'UP-AI'").update();
        }
    }

    @Test
    void ticketsAreEncodedAfterTheAiComesBack() throws InterruptedException {
        waitForTicketVectors();
        jdbc.sql("delete from phrase_vectors").update();
        SEEN.clear();
        broken = true;
        byte[] file = Workbooks.of(
                Workbooks.HEADINGS,
                List.of("UP-AI", "Calendar slot missing", "Appointment", "Closed", "2026-12-01", "Refreshed it."));
        try {
            assertThat(upload("approver", "/api/admin/incidents?source=SYNTHETIC", file)
                            .status())
                    .isEqualTo(200);
            for (int i = 0; i < 100 && SEEN.isEmpty(); i++) Thread.sleep(50);
            assertThat(SEEN).isNotEmpty();
            broken = false;
            waitForTicketVectors();
        } finally {
            jdbc.sql("delete from tickets where ticket_no = 'UP-AI'").update();
        }
    }

    /** After a failure the app encodes again when the next unclear question arrives, so waiting alone is not enough. */
    void waitForTicketVectors() throws InterruptedException {
        String missing = "select count(*) from tickets t where 2 > (select count(*) from phrase_vectors v"
                + " where v.phrase in (t.clean_text, t.full_text)) and t.full_text is distinct from t.clean_text";
        for (int i = 0; i < 100 && jdbc.sql(missing).query(Integer.class).single() > 0; i++) {
            if (i % 10 == 0) ask("dealer", "qwxz vvkk");
            Thread.sleep(100);
        }
        assertThat(jdbc.sql(missing).query(Integer.class).single()).isZero();
    }

    @Test
    void chatWorksWhenAiFails() {
        broken = true;
        assertThat(ask("dealer", "cash paper vanished xx").status()).isEqualTo(200);
        assertThat(ask("dealer", "irn not generated").last().get("text").asString())
                .isEqualTo("Which screen are you on?");
        assertThat(explain(explained()).status()).isEqualTo(204);
    }

    @Test
    void simpleWordsAreAddedAfterApprovedExplanationWithSameButtons() {
        Reply before = explained();
        Reply r = explain(before);
        assertThat(r.last().get("kind").asString()).isEqualTo("AI");
        assertThat(r.last().get("text").asString()).isEqualTo(reply);
        assertThat(r.last().get("buttons")).isEqualTo(before.last().get("buttons"));
        assertThat(jdbc.sql("select count(*) from messages where conversation_id = ?::uuid"
                                + " and model_version is not null")
                        .param(r.id())
                        .query(Long.class)
                        .single())
                .isEqualTo(1);
    }

    @Test
    void answerWithNumbersOrLinksNotInTheFixIsThrownAway() {
        reply = "Wait 45 minutes and restart.";
        assertThat(explain(explained()).status()).isEqualTo(204);
        reply = "Go to www.example.com for help.";
        assertThat(explain(explained()).status()).isEqualTo(204);
    }

    @Test
    void aiGetsOnlyMaskedText() {
        Reply r = say(
                "dealer",
                press("dealer", ask("dealer", "irn not generated"), "Create invoice"),
                "how to check, call me 9000000000");
        explain(r);
        assertThat(SEEN.toString()).contains("[PHONE]").doesNotContain("9000000000");
    }

    @Test
    void aiDoesNotWriteAnythingUnlessItIsSwitchedOn() {
        String url = "http://127.0.0.1:" + OLLAMA.getAddress().getPort();
        var settings = new AiSettings(true, false, url, "e", "c", java.time.Duration.ZERO);
        var ollama = new OllamaClient(settings, call -> {});
        assertThat(new OllamaStepRewriter(ollama, settings).rewrite("Open the bill.", "Read it.", null))
                .isEmpty();
        assertThat(SEEN).noneMatch(request -> request.contains("\"messages\""));
        assertThat(new OllamaMeaningEncoder(ollama, settings, call -> {}).encodeQuestion("hello"))
                .isPresent();
    }

    @Test
    void lateAnswerIsDroppedIfUserMovedAhead() {
        Reply r = explained();
        duringReply = () -> press("dealer", r, "Processed");
        assertThat(explain(r).status()).isEqualTo(204);
        assertThat(call("dealer", HttpMethod.GET, "/api/conversations/" + r.id(), null)
                        .last()
                        .get("kind")
                        .asString())
                .isEqualTo("STEP");
    }

    private JsonNode newestLogged() {
        return call("team", HttpMethod.GET, "/api/admin/requests", null)
                .body()
                .get("requests")
                .get(0);
    }

    @Test
    void tokensOfEveryAiCallAreInTheRequestLog() {
        String text = "cash paper vanished " + System.nanoTime();
        ask("dealer", text);
        JsonNode first = newestLogged();
        assertThat(first.get("inputTokens").asInt()).isEqualTo(7);
        assertThat(first.get("outputTokens").asInt()).isZero();
        assertThat(first.get("aiCalls").get(0).get("purpose").asString()).isEqualTo("QUESTION");
        ask("dealer", text);
        assertThat(newestLogged().get("inputTokens").asInt()).isZero();
        assertThat(newestLogged().get("aiCalls").get(0).get("remembered").asBoolean())
                .isTrue();
    }

    @Test
    void simplerWordsAreLoggedWithInputAndOutputTokens() {
        explain(explained());
        assertThat(newestLogged().get("input").asString()).isEqualTo("SIMPLER_WORDS");
        assertThat(newestLogged().get("inputTokens").asInt()).isEqualTo(20);
        assertThat(newestLogged().get("outputTokens").asInt()).isEqualTo(9);
        assertThat(newestLogged().get("answer").asString()).isEqualTo(reply);
    }

    @Test
    void aFailedAiCallIsVisibleInTheLog() {
        broken = true;
        ask("dealer", "cash paper vanished " + System.nanoTime());
        assertThat(newestLogged().get("aiCalls").get(0).get("ok").asBoolean()).isFalse();
    }

    @Test
    void otherUserCannotAskForSimpleWords() {
        Reply r = explained();
        assertThat(call("dealer-x", HttpMethod.POST, "/api/conversations/" + r.id() + "/simple-words", null)
                        .status())
                .isEqualTo(404);
    }

    @Test
    void nothingIsAddedWhenNoExplanationWasAsked() {
        assertThat(explain(ask("dealer", "irn not generated")).status()).isEqualTo(204);
    }
}
