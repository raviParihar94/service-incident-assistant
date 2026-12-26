package com.incidentassistant.incident;

import java.util.List;

record IncidentDetail(
        String ticketNo,
        String title,
        String type,
        String status,
        String date,
        String solution,
        List<String> steps,
        boolean stepsWritten) {}
