package com.incidentassistant.upload;

import com.incidentassistant.text.PersonalData;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.regex.Pattern;

/** Turns a row into an incident, or says what is wrong with it. */
final class RowChecker {
    private static final Pattern TICKET_NO = Pattern.compile("[A-Za-z0-9][A-Za-z0-9/_.#-]{0,49}");
    private static final Map<Column, Integer> LONGEST =
            Map.of(Column.TITLE, 300, Column.TYPE, 80, Column.STATUS, 40, Column.SOLUTION, 2000, Column.STEPS, 4000);
    private static final LocalDate OLDEST = LocalDate.of(2000, 1, 1);

    private final IncidentTable table;
    private final LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

    RowChecker(IncidentTable table) {
        this.table = table;
    }

    static class BadRow extends Exception {
        BadRow(String message) {
            super(message);
        }
    }

    NewIncident check(SheetRow row) throws BadRow {
        String ticketNo = required(row, Column.TICKET_NO);
        if (!TICKET_NO.matcher(ticketNo).matches())
            throw new BadRow("Ticket number can have only letters, numbers and - / _ . #");
        String title = masked(required(row, Column.TITLE), Column.TITLE);
        String type = masked(required(row, Column.TYPE), Column.TYPE);
        String status = status(masked(required(row, Column.STATUS), Column.STATUS));
        LocalDate date = date(required(row, Column.CREATED));
        String solution = masked(table.value(row, Column.SOLUTION), Column.SOLUTION);
        String steps = masked(table.value(row, Column.STEPS), Column.STEPS);
        return new NewIncident(
                ticketNo,
                title,
                type,
                status,
                date,
                solution.isEmpty() ? null : solution,
                steps.isEmpty() ? null : steps);
    }

    private String required(SheetRow row, Column column) throws BadRow {
        String value = table.value(row, column);
        if (value.isEmpty()) throw new BadRow(column.label + " is empty.");
        return value;
    }

    /** Checks the length first, so hiding personal data stays fast on very long text. */
    private static String masked(String value, Column column) throws BadRow {
        int longest = LONGEST.get(column);
        if (value.length() > longest)
            throw new BadRow(column.label + " is too long. The limit is " + longest + " letters.");
        return PersonalData.mask(value);
    }

    private static String status(String value) {
        return switch (value.toLowerCase()) {
            case "resolved", "solved" -> "Resolved";
            case "closed" -> "Closed";
            default -> value;
        };
    }

    private LocalDate date(String value) throws BadRow {
        LocalDate date = DateReader.read(value)
                .orElseThrow(() -> new BadRow("Date created is not a date. Write it like 25/11/2026."));
        if (date.isAfter(today)) throw new BadRow("Date created is in the future.");
        if (date.isBefore(OLDEST)) throw new BadRow("Date created is too old.");
        return date;
    }
}
