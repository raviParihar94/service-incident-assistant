package com.incidentassistant.upload;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class UploadRepository {
    private final JdbcClient jdbc;

    UploadRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Set<String> savedTicketNos(Collection<String> ticketNos) {
        if (ticketNos.isEmpty()) return Set.of();
        return new HashSet<>(jdbc.sql("select ticket_no from tickets where ticket_no in (:all)")
                .param("all", ticketNos)
                .query(String.class)
                .list());
    }

    List<String> types() {
        return jdbc.sql("select name from categories").query(String.class).list();
    }

    long startUpload(String user) {
        return jdbc.sql("insert into uploads(created_by) values (:user) returning id")
                .param("user", user)
                .query(Long.class)
                .single();
    }

    void addType(String name) {
        jdbc.sql("insert into categories(name) values (:name) on conflict do nothing")
                .param("name", name)
                .update();
    }

    /** false: someone else added the same ticket in the meantime. */
    boolean add(NewIncident incident, String searchText, Source source, long uploadId) {
        return jdbc.sql("""
                insert into tickets(ticket_no, category_id, title, clean_text, status, resolution_notes, steps,
                  created_at, source, upload_id)
                select :ticketNo, id, :title, :searchText, :status, :solution, :steps, :date, :source, :uploadId
                from categories where lower(name) = lower(:type)
                on conflict (ticket_no) do nothing""")
                        .param("ticketNo", incident.ticketNo())
                        .param("title", incident.title())
                        .param("searchText", searchText)
                        .param("status", incident.status())
                        .param("solution", incident.solution())
                        .param("steps", incident.steps())
                        .param("date", incident.date())
                        .param("source", source.name())
                        .param("uploadId", uploadId)
                        .param("type", incident.type())
                        .update()
                == 1;
    }
}
