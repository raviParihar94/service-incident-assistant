package com.incidentassistant.fix;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.incidentassistant.ApiTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class FixApiTest extends ApiTest {
    Map<String, Object> fix(String problem, String code) {
        return new HashMap<>(Map.of(
                "problem",
                problem,
                "phrases",
                List.of(problem + " again"),
                "type",
                "Warranty",
                "screen",
                "Claim list",
                "errorCode",
                code,
                "checklist",
                "Claim no.",
                "audience",
                "ALL",
                "likelyCause",
                "A filter is on, call 9000000000",
                "steps",
                List.of(
                        Map.of("instruction", "Clear all filters.", "explanation", "Call 9000000000"),
                        Map.of("instruction", "Search again.", "explanation", ""))));
    }

    long save(Map<String, Object> f) {
        Reply r = call("team", HttpMethod.POST, "/api/admin/fixes", f);
        assertThat(r.status()).isEqualTo(201);
        return r.body().get("id").asLong();
    }

    int approve(String who, long id) {
        return approve(who, id, versionOf(id));
    }

    int approve(String who, long id, int version) {
        return call(who, HttpMethod.POST, "/api/admin/fixes/" + id + "/approve?version=" + version, null)
                .status();
    }

    int versionOf(long id) {
        return jdbc.sql("select version from fixes where id = ?")
                .param(id)
                .query(Integer.class)
                .single();
    }

    String statusOf(long id) {
        return jdbc.sql("select status from fixes where id = ?")
                .param(id)
                .query(String.class)
                .single();
    }

    int retire(String who, long id) {
        return call(who, HttpMethod.POST, "/api/admin/fixes/" + id + "/retire", null)
                .status();
    }

    @Test
    void loginIsNeeded() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void dealerCannotSeeOrSaveFixes() {
        assertThat(call("dealer", HttpMethod.GET, "/api/admin/fixes", null).status())
                .isEqualTo(403);
        assertThat(call("dealer", HttpMethod.POST, "/api/admin/fixes", fix("Blocked thing", ""))
                        .status())
                .isEqualTo(403);
    }

    @Test
    void savedFixIsUsedOnlyAfterApproval() {
        long id = save(fix("Warranty claim invisible", "ERR-200"));
        assertThat(ask("dealer", "warranty claim invisible").last().path("kind").asString())
                .isNotEqualTo("STEP");
        assertThat(approve("team", id)).isEqualTo(403);
        assertThat(approve("approver", id)).isEqualTo(200);
        Reply r = ask("dealer", "warranty claim invisible");
        assertThat(r.last().get("step").get("instruction").asString()).isEqualTo("Clear all filters.");
        assertThat(ask("dealer", "getting err-200 on screen")
                        .last()
                        .get("step")
                        .get("instruction")
                        .asString())
                .isEqualTo("Clear all filters.");
        assertThat(r.body().get("solution").get("likelyCause").asString()).isEqualTo("A filter is on, call [PHONE]");
        r = press("dealer", r, "Explain more");
        assertThat(r.last().get("text").asString()).contains("[PHONE]");
        r = press("dealer", press("dealer", r, "No, still same"), "No, still same");
        assertThat(r.last().get("text").asString()).contains("Please add: Claim no.");
    }

    @Test
    void changeToAnApprovedFixIsANewDraftAndTheChatKeepsTheOldOne() {
        var f = fix("Tyre rotation missing", "");
        long id = save(f);
        approve("approver", id);
        Reply open = ask("dealer", "tyre rotation missing");
        assertThat(call("team", HttpMethod.PUT, "/api/admin/fixes/" + id, f).status())
                .isEqualTo(409);
        long changed = save(f);
        assertThat(ask("dealer", "tyre rotation missing").last().path("kind").asString())
                .isEqualTo("STEP");
        assertThat(approve("approver", changed)).isEqualTo(200);
        assertThat(press("dealer", open, "No, still same").last().get("text").asString())
                .contains("This fix was changed");
    }

    @Test
    void internalFixIsHiddenFromDealer() {
        var f = fix("Margin defect verify", "INT-900");
        f.put("audience", "INTERNAL");
        approve("approver", save(f));
        assertThat(ask("dealer", "margin defect verify").body().toString())
                .doesNotContain("Margin defect verify", "Clear all filters");
        assertThat(ask("dealer", "error int-900").body().toString()).doesNotContain("Clear all filters");
        assertThat(ask("team", "margin defect verify").last().get("kind").asString())
                .isEqualTo("STEP");
    }

    @Test
    void onlyTeamAndApproverSeeTheTop15Dashboard() {
        assertThat(call("dealer", HttpMethod.GET, "/api/admin/top-incidents", null)
                        .status())
                .isEqualTo(403);
        assertThat(call("approver", HttpMethod.GET, "/api/admin/top-incidents", null)
                        .status())
                .isEqualTo(200);
    }

    @Test
    void newerApprovedFixReplacesOldOne() {
        long a = save(fix("Coupon rejected", ""));
        approve("approver", a);
        long b = save(fix("Coupon rejected", ""));
        assertThat(approve("approver", b)).isEqualTo(200);
        assertThat(jdbc.sql("select status from fixes where id = ?")
                        .param(a)
                        .query(String.class)
                        .single())
                .isEqualTo("RETIRED");
    }

    @Test
    void incompleteFixIsRejected() {
        var f = fix("No steps", "");
        f.put("steps", List.of());
        assertThat(call("team", HttpMethod.POST, "/api/admin/fixes", f).status())
                .isEqualTo(400);
    }

    @Test
    void onlyADraftCanBeDeleted() {
        long id = save(fix("Battery swap blocked", ""));
        approve("approver", id);
        for (String who : List.of("team", "approver"))
            assertThat(call(who, HttpMethod.DELETE, "/api/admin/fixes/" + id, null)
                            .status())
                    .isEqualTo(409);
        retire("approver", id);
        assertThat(call("approver", HttpMethod.DELETE, "/api/admin/fixes/" + id, null)
                        .status())
                .isEqualTo(409);
        assertThat(call("team", HttpMethod.DELETE, "/api/admin/fixes/" + save(fix("Battery swap blocked", "")), null)
                        .status())
                .isEqualTo(204);
        assertThat(call("team", HttpMethod.DELETE, "/api/admin/fixes/999999", null)
                        .status())
                .isEqualTo(404);
    }

    @Test
    void approverTakesAFixOutOfUseAndBringsItBack() {
        long id = save(fix("Wheel balance blocked", ""));
        assertThat(retire("approver", id)).isEqualTo(409);
        approve("approver", id);
        Reply open = ask("dealer", "wheel balance blocked");
        assertThat(retire("team", id)).isEqualTo(403);
        assertThat(retire("approver", id)).isEqualTo(200);
        assertThat(ask("dealer", "wheel balance blocked").last().path("kind").asString())
                .isNotEqualTo("STEP");
        assertThat(press("dealer", open, "No, still same").last().get("text").asString())
                .contains("This fix was changed");
        assertThat(approve("approver", id)).isEqualTo(200);
        assertThat(ask("dealer", "wheel balance blocked").last().path("kind").asString())
                .isEqualTo("STEP");
    }

    @Test
    void nobodyApprovesTheirOwnWork() {
        var f = fix("Seat cover pending", "");
        long own = call("approver", HttpMethod.POST, "/api/admin/fixes", f)
                .body()
                .get("id")
                .asLong();
        assertThat(approve("approver", own)).isEqualTo(403);
        assertThat(statusOf(own)).isEqualTo("DRAFT");
        assertThat(approve("approver-b", own)).isEqualTo(200);
        long team = save(fix("Seat belt pending", ""));
        call("approver", HttpMethod.PUT, "/api/admin/fixes/" + team, fix("Seat belt pending", ""));
        assertThat(approve("approver", team)).isEqualTo(403);
        call("team", HttpMethod.PUT, "/api/admin/fixes/" + team, fix("Seat belt pending", ""));
        assertThat(approve("approver", team)).isEqualTo(200);
    }

    @Test
    void refusedApprovalLeavesTheFixInUseAlone() {
        long used = save(fix("Wiper order blocked", ""));
        approve("approver", used);
        long own = call("approver", HttpMethod.POST, "/api/admin/fixes", fix("Wiper order blocked", ""))
                .body()
                .get("id")
                .asLong();
        assertThat(approve("approver", own)).isEqualTo(403);
        assertThat(statusOf(used)).isEqualTo("APPROVED");
    }

    @Test
    void approvalOfAVersionThatWasChangedMeanwhileIsRefused() {
        long id = save(fix("Horn check missing", ""));
        int read = versionOf(id);
        call("team", HttpMethod.PUT, "/api/admin/fixes/" + id, fix("Horn check missing", ""));
        assertThat(approve("approver", id, read)).isEqualTo(409);
        assertThat(statusOf(id)).isEqualTo("DRAFT");
        assertThat(approve("approver", id)).isEqualTo(200);
        assertThat(approve("approver", id)).isEqualTo(409);
    }
}
