package com.incidentassistant.upload;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** The Excel columns that are read, with their other names. Other columns, such as a customer name, are never read. */
enum Column {
    TICKET_NO(
            "Ticket number",
            true,
            "ticket no",
            "ticket id",
            "ticket",
            "incident number",
            "incident no",
            "incident id",
            "incident"),
    TITLE("Title", true, "subject", "summary", "short description", "problem", "issue"),
    TYPE("Type", true, "issue type", "incident type", "category"),
    STATUS("Status", true, "state"),
    CREATED(
            "Date created",
            true,
            "created",
            "created on",
            "created at",
            "created date",
            "date",
            "opened",
            "opened on",
            "open date"),
    SOLUTION("Solution", false, "resolution", "resolution notes", "resolution note", "fix"),
    STEPS("Steps followed", false, "steps", "steps taken", "actions taken");

    final String label;
    final boolean required;
    private final List<String> otherNames;

    Column(String label, boolean required, String... otherNames) {
        this.label = label;
        this.required = required;
        this.otherNames = List.of(otherNames);
    }

    static Optional<Column> of(String heading) {
        String name =
                heading.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").strip();
        return Arrays.stream(values())
                .filter(c -> c.label.toLowerCase(Locale.ROOT).equals(name) || c.otherNames.contains(name))
                .findFirst();
    }
}
