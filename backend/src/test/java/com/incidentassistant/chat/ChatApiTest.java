package com.incidentassistant.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class ChatApiTest extends ApiTest {
    @Test
    void typoStillFindsProblemAndAsksForScreen() {
        Reply r = ask("dealer", "irn not genrate");
        assertThat(r.status()).isEqualTo(200);
        assertThat(r.last().get("text").asString()).isEqualTo("Which screen are you on?");
        assertThat(r.last().get("buttons")).hasSize(3);
    }

    @Test
    void showsHowSameTypeWasSolvedBeforeMostUsedFirst() {
        var past = ask("dealer", "IRN not generated").message("PAST").get("past");
        assertThat(past.get("total").asInt()).isEqualTo(17);
        assertThat(past.get("notRecorded").asInt()).isEqualTo(3);
        assertThat(past.get("items").get(0).get("solution").asString()).contains("GSTIN");
        assertThat(past.get("items").get(0).get("ticketNos")).hasSize(9);
    }

    @Test
    void similarIncidentsCarryStatusPercentAndSolution() {
        var m = ask("dealer", "IRN not generated").body().get("matches").get(0);
        assertThat(m.get("ticketNo").asString()).isEqualTo("DEMO-101");
        assertThat(m.get("similarity").asInt()).isEqualTo(100);
        assertThat(m.get("status").asString()).isEqualTo("Resolved");
        assertThat(m.get("solution").asString()).contains("GSTIN");
    }

    @Test
    void unsolvedStepsEndInTicketDraftWithEverythingTried() {
        Reply r = press("dealer", ask("dealer", "irn not generated"), "Create invoice");
        assertThat(r.last().get("step").get("no").asInt()).isEqualTo(1);
        assertThat(r.last().get("step").get("total").asInt()).isEqualTo(3);
        r = say("dealer", r, "not processed");
        r = say("dealer", r, "how to check");
        assertThat(r.last().get("text").asString()).contains("exactly 15");
        r = press("dealer", r, "Yes, it is correct");
        r = say("dealer", r, "no");
        assertThat(r.last().get("kind").asString()).isEqualTo("DRAFT");
        assertThat(r.last().get("text").asString())
                .contains(
                        "Problem: irn not generated", "Screen: Create invoice", "Answer: not processed", "3. Go back");
        assertThat(r.body().get("state").asString()).isEqualTo("ESCALATED");
    }

    @Test
    void solvedChatStoresFeedback() {
        Reply r = press("dealer", ask("dealer", "irn not generated"), "Create invoice");
        r = press("dealer", r, "Processed");
        assertThat(r.last().get("step").get("total").asInt()).isEqualTo(2);
        r = press("dealer", r, "Yes, it worked");
        assertThat(r.body().get("state").asString()).isEqualTo("RESOLVED");
        r = press("dealer", r, "Yes, useful");
        assertThat(jdbc.sql("select is_correct from feedback where conversation_id = ?::uuid")
                        .param(r.id())
                        .query(Boolean.class)
                        .single())
                .isTrue();
    }

    @Test
    void screenNamedByUserIsNotAskedAgain() {
        assertThat(ask("dealer", "irn not generated in print invoice")
                        .last()
                        .get("kind")
                        .asString())
                .isEqualTo("STEP");
    }

    @Test
    void problemNameThatContainsAScreenNameStillAsksScreen() {
        assertThat(ask("dealer", "job card not getting close")
                        .last()
                        .get("text")
                        .asString())
                .isEqualTo("Which screen are you on?");
    }

    @Test
    void helpLinkScreenIsNotAskedAgain() {
        Reply r = call("dealer", HttpMethod.POST, "/api/conversations", Map.of("screen", "BIL-02"));
        assertThat(say("dealer", r, "irn not generated")
                        .last()
                        .get("step")
                        .get("instruction")
                        .asString())
                .contains("look for the IRN number");
    }

    @Test
    void unclearProblemGivesChoices() {
        Reply r = ask("dealer", "bill not coming from system");
        assertThat(r.last().get("buttons")).hasSize(4);
        assertThat(press("dealer", r, "IRN not generated").last().get("text").asString())
                .isEqualTo("Which screen are you on?");
    }

    @Test
    void textItCannotUnderstandIsAskedOnceThenDrafted() {
        Reply r = ask("dealer", "asdf qwerty");
        assertThat(r.last().get("text").asString()).contains("did not understand");
        assertThat(say("dealer", r, "zzz").last().get("kind").asString()).isEqualTo("DRAFT");
    }

    @Test
    void ticketKeepsBothMessagesThatWereNotUnderstood() {
        Reply r = say("dealer", ask("dealer", "asdf qwerty"), "zzz vvkk");
        assertThat(r.last().get("text").asString()).contains("Problem: asdf qwerty. zzz vvkk");
    }

    @Test
    void aSecondMessageThatIsUnderstoodReplacesTheFirst() {
        Reply r = say("dealer", ask("dealer", "asdf qwerty"), "irn not generated");
        assertThat(r.last().get("text").asString()).isEqualTo("Which screen are you on?");
        assertThat(r.body().get("matches").get(0).get("similarity").asInt()).isEqualTo(100);
    }

    @Test
    void personalDataIsNeverStored() {
        Reply r = ask("dealer", "irn not generated call 9000000000");
        assertThat(r.body().toString()).contains("[PHONE]").doesNotContain("9000000000");
        assertThat(jdbc.sql("select count(*) from messages where payload::text like '%9000000000%' or masked_text like "
                                + "'%9000000000%'")
                        .query(Long.class)
                        .single())
                .isZero();
    }

    @Test
    void chatOfAnotherUserIsHidden() {
        Reply mine = ask("dealer-a", "irn not generated");
        assertThat(call("dealer-b", HttpMethod.GET, "/api/conversations/" + mine.id(), null)
                        .status())
                .isEqualTo(404);
        assertThat(say("dealer-b", mine, "hello").status()).isEqualTo(404);
    }

    @Test
    void oldButtonCannotBePressedAgain() {
        Reply first = ask("dealer", "irn not generated");
        press("dealer", first, "Create invoice");
        assertThat(press("dealer", first, "Create invoice").status()).isEqualTo(409);
    }

    @Test
    void emptyMessageIsRejected() {
        assertThat(say("dealer", open("dealer"), "  ").status()).isEqualTo(400);
    }

    @Test
    void recentShowsOnlyOwnQuestionsAndCommonShowsCleanNames() {
        ask("dealer-r", "irn not genrate");
        Reply recent = call("dealer-r", HttpMethod.GET, "/api/me/recent", null);
        assertThat(recent.body()).hasSize(1);
        assertThat(recent.body().get(0).get("text").asString()).isEqualTo("irn not genrate");
        Reply common = call("dealer-r", HttpMethod.GET, "/api/common-questions", null);
        assertThat(common.body()).hasSizeBetween(5, 6);
        assertThat(common.body().toString()).contains("IRN not generated").doesNotContain("genrate");
    }

    @Test
    void recentAlsoShowsChatsWithoutAFix() {
        ask("dealer-q", "asdf qwerty");
        assertThat(recent("dealer-q")).isEmpty();
        Reply choosing = ask("dealer-q", "bill not coming from system");
        assertThat(recent("dealer-q")).containsExactly("bill not coming from system");
        press("dealer-q", choosing, "None of these");
        say("dealer-q", ask("dealer-q", "zzz"), "vvkk");
        assertThat(recent("dealer-q")).containsExactly("zzz. vvkk", "bill not coming from system");
    }

    private List<String> recent(String who) {
        return call(who, HttpMethod.GET, "/api/me/recent", null).body().findValuesAsString("text");
    }

    @Test
    void afterSolvingUserCanTypeANewProblemInOwnWords() {
        Reply r = press("dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "Processed");
        r = say("dealer", press("dealer", r, "Yes, it worked"), "stock showing nil in system");
        assertThat(r.body().toString())
                .doesNotContain("Please select one of these")
                .contains("Part stock showing zero");
    }

    @Test
    void solutionShowsTypeCauseAndEveryStepWithProgress() {
        Reply r = ask("dealer", "irn not generated");
        var s = r.body().get("solution");
        assertThat(s.get("problem").asString()).isEqualTo("IRN not generated");
        assertThat(s.get("match").asString()).isEqualTo("HIGH");
        assertThat(s.get("similarCount").asInt()).isEqualTo(17);
        assertThat(s.get("steps")).isEmpty();
        s = press("dealer", press("dealer", r, "Create invoice"), "Not processed")
                .body()
                .get("solution");
        assertThat(s.get("likelyCause").asString()).isNotBlank();
        assertThat(s.get("checklist").asString()).isNotBlank();
        assertThat(s.get("steps").get(0).get("state").asString()).isEqualTo("DONE");
        assertThat(s.get("steps").findValuesAsString("state").stream().filter("CURRENT"::equals))
                .hasSize(1);
    }

    @Test
    void noSolutionIsShownUntilProblemIsKnown() {
        assertThat(open("dealer").body().get("solution").isNull()).isTrue();
        assertThat(ask("dealer", "bill not coming from system")
                        .body()
                        .get("solution")
                        .isNull())
                .isTrue();
    }

    @Test
    void dashboardShowsTop15IncidentsMostFrequentFirst() {
        var top = call("team", HttpMethod.GET, "/api/admin/top-incidents", null).body();
        assertThat(top).hasSize(15);
        var first = top.get(0);
        assertThat(first.get("title").asString()).isEqualTo("IRN not generated");
        assertThat(first.get("count").asInt()).isEqualTo(17);
        assertThat(first.get("hasFix").asBoolean()).isTrue();
        assertThat(first.get("solution").asString()).contains("GSTIN");
        for (int i = 1; i < 15; i++)
            assertThat(top.get(i).get("count").asInt())
                    .isLessThanOrEqualTo(top.get(i - 1).get("count").asInt());
    }

    /** The demo data ends on 27 November. The list covers the 30 days that end with the newest ticket. */
    @Test
    void aNewMonthDoesNotEmptyTheTop15() {
        String add = "insert into tickets(ticket_no, category_id, title, clean_text, status, created_at, source) "
                + "select 'TOP-' || ?, id, 'Top test', 'top test', 'Closed', ?::date, 'SYNTHETIC' from "
                + "categories where name = 'Reports'";
        int before = countOf("Reports");
        jdbc.sql(add).params(1, "2026-12-01").update();
        jdbc.sql(add).params(2, "2026-11-02").update();
        jdbc.sql(add).params(3, "2026-11-01").update();
        try {
            assertThat(call("team", HttpMethod.GET, "/api/admin/top-incidents", null)
                            .body())
                    .hasSize(15);
            assertThat(countOf("Reports")).isEqualTo(before + 2);
            assertThat(call("team", HttpMethod.GET, "/api/stats", null)
                            .body()
                            .get("topFrom")
                            .asString())
                    .isEqualTo("2026-11-02");
        } finally {
            jdbc.sql("delete from tickets where ticket_no like 'TOP-%'").update();
        }
    }

    private int countOf(String type) {
        for (var top :
                call("team", HttpMethod.GET, "/api/admin/top-incidents", null).body())
            if (top.get("type").asString().equals(type)) return top.get("count").asInt();
        return 0;
    }

    @Test
    void userSees15IncidentsOfTheSameTypeClosestFirst() {
        var m = ask("dealer", "irn not generated").body().get("matches");
        assertThat(m).hasSize(15);
        for (int i = 0; i < 15; i++) {
            assertThat(m.get(i).get("type").asString()).isEqualTo("IRN / e-invoice");
            if (i > 0)
                assertThat(m.get(i).get("similarity").asInt())
                        .isLessThanOrEqualTo(m.get(i - 1).get("similarity").asInt());
        }
    }

    @Test
    void statsCountPastIncidents() {
        var s = call("dealer", HttpMethod.GET, "/api/stats", null).body();
        assertThat(s.get("incidents").asInt()).isEqualTo(106);
        assertThat(s.get("types").asInt()).isEqualTo(15);
        assertThat(s.get("to").asString()).isEqualTo("2026-11-27");
    }
}
