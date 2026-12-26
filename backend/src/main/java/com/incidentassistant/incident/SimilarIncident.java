package com.incidentassistant.incident;

public record SimilarIncident(
        String ticketNo, String title, String type, String status, String date, int similarity, String solution) {}
