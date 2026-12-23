package com.incidentassistant.fix;

/** next: agle step ka number, DONE ya FAIL */
public record Option(String label, String next) {
    public static final String DONE = "DONE";
    public static final String FAIL = "FAIL";
}
