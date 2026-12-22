package com.incidentassistant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class FixApiTest extends ApiTest {
    Map<String, Object> fix(String problem, String code) {
        return new HashMap<>(Map.of("problem", problem, "phrases", List.of(problem + " again"), "type", "Warranty", "screen", "Claim list",
            "errorCode", code, "checklist", "Claim no.", "audience", "ALL",
            "likelyCause", "A filter is on, call 9000000000",
            "steps", List.of(Map.of("instruction", "Clear all filters.", "explanation", "Call 9000000000"), Map.of("instruction", "Search again.", "explanation", ""))));
    }

    long save(Map<String, Object> f) {
        Reply r = call("team", HttpMethod.POST, "/api/admin/fixes", f);
        assertThat(r.status()).isEqualTo(201);
        return r.body().get("id").asLong();
    }

    int approve(String who, long id) { return call(who, HttpMethod.POST, "/api/admin/fixes/" + id + "/approve", null).status(); }

    @Test
    void loginIsNeeded() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void dealerCannotSeeOrSaveFixes() {
        assertThat(call("dealer", HttpMethod.GET, "/api/admin/fixes", null).status()).isEqualTo(403);
        assertThat(call("dealer", HttpMethod.POST, "/api/admin/fixes", fix("Blocked thing", "")).status()).isEqualTo(403);
    }

    @Test
    void savedFixIsUsedOnlyAfterApproval() {
        long id = save(fix("Warranty claim invisible", "ERR-200"));
        assertThat(ask("dealer", "warranty claim invisible").last().path("kind").asString()).isNotEqualTo("STEP");
        assertThat(approve("team", id)).isEqualTo(403);
        assertThat(approve("approver", id)).isEqualTo(200);
        Reply r = ask("dealer", "warranty claim invisible");
        assertThat(r.last().get("step").get("instruction").asString()).isEqualTo("Clear all filters.");
        assertThat(ask("dealer", "getting err-200 on screen").last().get("step").get("instruction").asString()).isEqualTo("Clear all filters.");
        assertThat(r.body().get("solution").get("likelyCause").asString()).isEqualTo("A filter is on, call [PHONE]");
        r = press("dealer", r, "Explain more");
        assertThat(r.last().get("text").asString()).contains("[PHONE]");
        r = press("dealer", press("dealer", r, "No, still same"), "No, still same");
        assertThat(r.last().get("text").asString()).contains("Please add: Claim no.");
    }

    @Test
    void editedFixNeedsApprovalAgain() {
        var f = fix("Tyre rotation missing", "");
        long id = save(f);
        approve("approver", id);
        Reply open = ask("dealer", "tyre rotation missing");
        assertThat(call("team", HttpMethod.PUT, "/api/admin/fixes/" + id, f).status()).isEqualTo(200);
        assertThat(ask("dealer", "tyre rotation missing").last().path("kind").asString()).isNotEqualTo("STEP");
        assertThat(press("dealer", open, "No, still same").last().get("text").asString()).contains("This fix was changed");
    }

    @Test
    void internalFixIsHiddenFromDealer() {
        var f = fix("Margin defect verify", "INT-900");
        f.put("audience", "INTERNAL");
        approve("approver", save(f));
        assertThat(ask("dealer", "margin defect verify").body().toString()).doesNotContain("Margin defect verify", "Clear all filters");
        assertThat(ask("dealer", "error int-900").body().toString()).doesNotContain("Clear all filters");
        assertThat(ask("team", "margin defect verify").last().get("kind").asString()).isEqualTo("STEP");
    }

    boolean dashboardHasFix(String who, String type) {
        for (var t : call(who, HttpMethod.GET, "/api/top-incidents", null).body()) if (type.equals(t.get("type").asString())) return t.get("hasFix").asBoolean();
        throw new AssertionError(type);
    }

    @Test
    void dashboardDoesNotTellDealerAboutInternalFix() {
        var f = fix("Estimate rounding secret", "");
        f.put("type", "Estimate");
        f.put("audience", "INTERNAL");
        approve("approver", save(f));
        assertThat(dashboardHasFix("team", "Estimate")).isTrue();
        assertThat(dashboardHasFix("dealer", "Estimate")).isFalse();
        assertThat(call("dealer", HttpMethod.GET, "/api/top-incidents", null).body().toString()).doesNotContain("secret");
    }

    @Test
    void newerApprovedFixReplacesOldOne() {
        long a = save(fix("Coupon rejected", ""));
        approve("approver", a);
        long b = save(fix("Coupon rejected", ""));
        assertThat(approve("approver", b)).isEqualTo(200);
        assertThat(jdbc.sql("select status from fixes where id = ?").param(a).query(String.class).single()).isEqualTo("DRAFT");
    }

    @Test
    void incompleteFixIsRejected() {
        var f = fix("No steps", "");
        f.put("steps", List.of());
        assertThat(call("team", HttpMethod.POST, "/api/admin/fixes", f).status()).isEqualTo(400);
    }

    @Test
    void deletedFixIsNoLongerUsed() {
        long id = save(fix("Battery swap blocked", ""));
        approve("approver", id);
        assertThat(call("team", HttpMethod.DELETE, "/api/admin/fixes/" + id, null).status()).isEqualTo(204);
        assertThat(ask("dealer", "battery swap blocked").last().path("kind").asString()).isNotEqualTo("STEP");
    }
}
