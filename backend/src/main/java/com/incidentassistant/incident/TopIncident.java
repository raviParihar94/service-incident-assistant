package com.incidentassistant.incident;

record TopIncident(String title, String type, int count, String lastSeen, String solution, boolean hasFix) {}
