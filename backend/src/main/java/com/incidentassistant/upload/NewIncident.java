package com.incidentassistant.upload;

import java.time.LocalDate;

/** Jaancha hua incident. Personal data isme aane se pehle hi chhip chuka hota hai. solution ya steps khaali ho to null. */
record NewIncident(String ticketNo, String title, String type, String status, LocalDate date, String solution, String steps) {
    /** Chat sirf band ho chuke incidents dikhati hai. */
    boolean solved() {
        return status.equals("Resolved") || status.equals("Closed");
    }
}
