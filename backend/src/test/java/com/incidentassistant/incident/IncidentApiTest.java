package com.incidentassistant.incident;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class IncidentApiTest extends ApiTest {
    @AfterEach
    void removeAdded() {
        jdbc.sql("delete from tickets where ticket_no like 'IN/%'").update();
    }

    Reply incident(String ticketNo) {
        return call("dealer", HttpMethod.GET, "/api/incidents/detail?ticketNo={no}", ticketNo, null);
    }

    void add(String ticketNo, String status, String steps, String solution) {
        jdbc.sql("""
                insert into tickets(ticket_no, category_id, title, clean_text, status, steps, resolution_notes, created_at, source)
                select ?, id, 'Slip missing', 'slip missing', ?, ?, ?, date '2026-11-05', 'SYNTHETIC' from categories where name = 'Job card'""")
            .params(ticketNo, status, steps, solution).update();
    }

    @Test
    void dealerSeesTheStepsFollowedInAnIncident() {
        add("IN/7", "Closed", "1. Opened the list\n2. Printed", "Printed.");
        var body = incident("IN/7").body();
        assertThat(body.get("title").asString()).isEqualTo("Slip missing");
        assertThat(body.get("type").asString()).isEqualTo("Job card");
        assertThat(body.get("date").asString()).isEqualTo("2026-11-05");
        assertThat(body.get("steps").toString()).isEqualTo("[\"Opened the list\",\"Printed\"]");
        assertThat(body.get("stepsWritten").asBoolean()).isTrue();
    }

    @Test
    void openAndUnknownIncidentsAreNotShown() {
        add("IN/8", "Open", null, null);
        assertThat(incident("IN/8").status()).isEqualTo(404);
        assertThat(incident("IN/99").status()).isEqualTo(404);
    }

    @Test
    void everyDemoIncidentWithASolutionHasWrittenSteps() {
        assertThat(jdbc.sql("select count(*) from tickets where ticket_no like 'DEMO-%' and resolution_notes is not null and steps is null")
            .query(Integer.class).single()).isZero();
        assertThat(incident("DEMO-101").body().get("steps").size()).isGreaterThan(2);
    }
}
