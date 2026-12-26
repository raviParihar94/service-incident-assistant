package com.incidentassistant.upload;

import static com.incidentassistant.upload.Workbooks.HEADINGS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.incidentassistant.ApiTest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class UploadApiTest extends ApiTest {
    private static final String CHECK = "/api/admin/incidents/check";
    private static final String ADD = "/api/admin/incidents?source=SYNTHETIC";
    private static final LocalDate DAY = LocalDate.of(2026, 11, 20);

    @AfterEach
    void removeUploaded() {
        jdbc.sql("delete from tickets where ticket_no like 'UP-%' or ticket_no = '1468974'")
                .update();
        jdbc.sql("delete from categories where name like 'Upload %'").update();
    }

    static List<Object> row(Object ticketNo, String title) {
        return List.of(ticketNo, title, "Job card", "Resolved", DAY, "Closed the open labour line.");
    }

    Map<String, Object> saved(String ticketNo) {
        return jdbc.sql("select t.*, t.created_at::text as day, c.name as type from tickets t join categories c on "
                        + "c.id = t.category_id where ticket_no = ?")
                .param(ticketNo)
                .query()
                .singleRow();
    }

    int count() {
        return jdbc.sql("select count(*) from tickets").query(Integer.class).single();
    }

    String problem(List<Object> row) {
        var body = upload("team", CHECK, Workbooks.of(HEADINGS, row)).body();
        assertThat(body.get("ready").asInt()).isZero();
        assertThat(body.get("problems").get(0).get("row").asInt()).isEqualTo(2);
        return body.get("problems").get(0).get("message").asString();
    }

    @Test
    void dealerCannotUploadAndOnlyApproverCanAdd() {
        byte[] file = Workbooks.of(HEADINGS, row("UP-1", "Job card stuck"));
        assertThat(upload("dealer", CHECK, file).status()).isEqualTo(403);
        assertThat(upload("dealer", ADD, file).status()).isEqualTo(403);
        assertThat(upload("team", ADD, file).status()).isEqualTo(403);
        assertThat(upload("team", CHECK, file).status()).isEqualTo(200);
    }

    @Test
    void checkShowsWhatWillHappenAndSavesNothing() {
        int before = count();
        var body = upload(
                        "team",
                        CHECK,
                        Workbooks.of(
                                HEADINGS,
                                row("UP-1", "Job card stuck"),
                                List.of("UP-2", "Key lost", "Upload new type", "Open", DAY, "")))
                .body();
        assertThat(body.get("rows").asInt()).isEqualTo(2);
        assertThat(body.get("ready").asInt()).isEqualTo(2);
        assertThat(body.get("solved").asInt()).isEqualTo(1);
        assertThat(body.get("newTypes").toString()).isEqualTo("[\"Upload new type\"]");
        assertThat(body.get("sample").get(0).get("title").asString()).isEqualTo("Job card stuck");
        assertThat(count()).isEqualTo(before);
    }

    @Test
    void checkCountsSolutionsThatSayNothing() {
        var empty = List.<Object>of("UP-2", "Job card open", "Job card", "Closed", DAY, "Issue resolved");
        var body = upload("team", CHECK, Workbooks.of(HEADINGS, row("UP-1", "Job card stuck"), empty))
                .body();
        assertThat(body.get("ready").asInt()).isEqualTo(2);
        assertThat(body.get("withSolution").asInt()).isEqualTo(1);
    }

    @Test
    void addedIncidentIsSavedAndShownToDealer() {
        var added = upload("approver", ADD, Workbooks.of(HEADINGS, row("UP-1", "Job card wheel nut torque pending")));
        assertThat(added.status()).isEqualTo(200);
        assertThat(added.body().get("ready").asInt()).isEqualTo(1);
        assertThat(saved("UP-1"))
                .containsEntry("type", "Job card")
                .containsEntry("source", "SYNTHETIC")
                .containsEntry("day", "2026-11-20");
        assertThat(jdbc.sql("select created_by from uploads where id = ?")
                        .param(saved("UP-1").get("upload_id"))
                        .query(String.class)
                        .single())
                .isEqualTo("approver");
        assertThat(ask("dealer", "job card wheel nut torque pending")
                        .body()
                        .get("matches")
                        .toString())
                .contains("UP-1");
    }

    @Test
    void personalDataIsHiddenBeforePreviewAndSaving() {
        byte[] file = Workbooks.of(
                HEADINGS,
                List.of(
                        "UP-1",
                        "Bill wrong for 9000000000",
                        "Job card",
                        "Closed",
                        DAY,
                        "Mailed a.b@example.com about MH12AB1234"));
        assertThat(upload("team", CHECK, file).body().toString())
                .contains("[PHONE]")
                .doesNotContain("9000000000")
                .doesNotContain("example.com");
        upload("approver", ADD, file);
        assertThat(saved("UP-1"))
                .containsEntry("title", "Bill wrong for [PHONE]")
                .containsEntry("clean_text", "invoice wrong for [phone]")
                .containsEntry("resolution_notes", "Mailed [EMAIL] about [VEHICLE]");
    }

    @Test
    void stepsColumnIsSavedWithPersonalDataHidden() {
        var headings = new ArrayList<>(HEADINGS);
        headings.add("Steps followed");
        var row = new ArrayList<>(row("UP-1", "Job card stuck"));
        row.add("1. Called 9000000000\n2. Closed the line");
        assertThat(upload("approver", ADD, Workbooks.of(headings, row)).status())
                .isEqualTo(200);
        assertThat(saved("UP-1")).containsEntry("steps", "1. Called [PHONE]\n2. Closed the line");
    }

    @Test
    void unknownColumnsAreNamedButNeverRead() {
        var headings = new ArrayList<>(HEADINGS);
        headings.add("Customer Name");
        var row = new ArrayList<>(row("UP-1", "Job card stuck"));
        row.add("Some Person");
        var body = upload("team", CHECK, Workbooks.of(headings, row)).body();
        assertThat(body.get("ignoredColumns").toString()).isEqualTo("[\"Customer Name\"]");
        assertThat(body.toString()).doesNotContain("Some Person");
    }

    @Test
    void savedTicketIsNotAddedTwice() {
        byte[] file = Workbooks.of(HEADINGS, row("UP-1", "Job card stuck"));
        upload("approver", ADD, file);
        int before = count();
        var again = upload("approver", ADD, file).body();
        assertThat(again.get("ready").asInt()).isZero();
        assertThat(again.get("alreadySaved").asInt()).isEqualTo(1);
        assertThat(count()).isEqualTo(before);
    }

    @Test
    void badRowIsReportedAndGoodRowsAreStillAdded() {
        var body = upload(
                        "approver",
                        ADD,
                        Workbooks.of(
                                HEADINGS,
                                row("UP-1", "Job card stuck"),
                                row("UP-1", "Same number"),
                                row("UP-3", " "),
                                row("UP-4", "Job card open")))
                .body();
        assertThat(body.get("ready").asInt()).isEqualTo(2);
        assertThat(body.get("problemCount").asInt()).isEqualTo(2);
        assertThat(body.get("problems").get(0).get("row").asInt()).isEqualTo(3);
        assertThat(body.get("problems").get(0).get("message").asString()).contains("more than once");
        assertThat(body.get("problems").get(1).get("message").asString()).contains("Title is empty");
        assertThat(saved("UP-1")).containsEntry("title", "Job card stuck");
    }

    @Test
    void otherHeadingNamesTitleLinesBlankRowsAndNumbersAreUnderstood() {
        upload(
                "approver",
                ADD,
                Workbooks.of(
                        List.of("Incident report"),
                        List.of(),
                        List.of(
                                "Incident ID",
                                "Short description",
                                "Category",
                                "State",
                                "Created On",
                                "Resolution Notes"),
                        List.of(1468974, "Job card stuck", "JOB CARD", "CLOSED", "20-Nov-2026", "Closed it."),
                        List.of("", " ")));
        assertThat(saved("1468974"))
                .containsEntry("type", "Job card")
                .containsEntry("status", "Closed")
                .containsEntry("day", "2026-11-20");
    }

    @ParameterizedTest
    @CsvSource({
        "05/11/2026",
        "5-11-2026",
        "2026-11-05",
        "05-Nov-2026",
        "5 nov 2026",
        "05/11/2026 14:30",
        "2026-11-05T14:30:00"
    })
    void datesTypedAsTextAreDayFirst(String text) {
        var body = upload(
                        "team",
                        CHECK,
                        Workbooks.of(HEADINGS, List.of("UP-1", "Job card stuck", "Job card", "Closed", text, "")))
                .body();
        assertThat(body.get("sample").get(0).get("date").asString()).isEqualTo("2026-11-05");
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2026", "yesterday", "2099-01-01", "11/25/2026", "05/11/26"})
    void wrongOrFutureDatesAreRefused(String text) {
        assertThat(problem(List.of("UP-1", "Job card stuck", "Job card", "Closed", text, "")))
                .contains("Date");
    }

    @Test
    void nameInTicketNumberColumnAndTooLongTextAreRefused() {
        assertThat(problem(row("Some Person", "Job card stuck"))).contains("Ticket number");
        assertThat(problem(row("UP-1", "x".repeat(301)))).contains("Title is too long");
    }

    @Test
    void missingColumnsAreNamed() {
        var reply = upload(
                "team", CHECK, Workbooks.of(List.of("Ticket number", "Title"), List.of("UP-1", "Job card stuck")));
        assertThat(reply.status()).isEqualTo(400);
        assertThat(reply.body().get("detail").asString())
                .contains("Type")
                .contains("Status")
                .contains("Date created")
                .doesNotContain("Solution");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not an excel file", "PK\u0003\u0004 broken"})
    void otherFilesAreRefusedWithAClearMessage(String content) {
        var reply = upload("team", CHECK, content.getBytes());
        assertThat(reply.status()).isEqualTo(400);
        assertThat(reply.body().get("detail").asString()).contains(".xlsx");
    }

    @Test
    void tooManyRowsAreRefused() {
        @SuppressWarnings("unchecked")
        List<Object>[] rows = new List[5002];
        rows[0] = HEADINGS;
        for (int i = 1; i < rows.length; i++) rows[i] = row("UP-" + i, "Job card stuck");
        assertThat(upload("team", CHECK, Workbooks.of(rows))
                        .body()
                        .get("detail")
                        .asString())
                .contains("5000");
    }

    @Test
    void sampleFilePassesItsOwnCheck() throws Exception {
        byte[] file = mvc.perform(
                        get("/api/admin/incidents/sample").with(user("team").roles("TEAM")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();
        var body = upload("team", CHECK, file).body();
        assertThat(body.get("ready").asInt()).isPositive();
        assertThat(body.get("problemCount").asInt()).isZero();
    }
}
