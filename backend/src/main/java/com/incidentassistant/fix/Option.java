package com.incidentassistant.fix;

/** next: number of the next step, DONE or FAIL */
public record Option(String label, String next) {
    public static final String DONE = "DONE";
    public static final String FAIL = "FAIL";
}
