package com.incidentassistant.incident;

/** from, to: the first and the last ticket. topFrom: the first day that the Top 15 counts. */
record Stats(int incidents, int types, String from, String to, String topFrom) {}
