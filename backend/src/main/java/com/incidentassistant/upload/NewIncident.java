package com.incidentassistant.upload;

import com.incidentassistant.text.SolutionNote;
import java.time.LocalDate;

/** A checked incident. Personal data is already hidden. An empty solution or empty steps are null. */
record NewIncident(
        String ticketNo, String title, String type, String status, LocalDate date, String solution, String steps) {
    boolean saysHow() {
        return SolutionNote.saysHow(solution);
    }

    /** The chat shows only incidents that are resolved or closed. */
    boolean solved() {
        return status.equals("Resolved") || status.equals("Closed");
    }
}
