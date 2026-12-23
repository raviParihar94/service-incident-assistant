package com.incidentassistant.incident;

import java.util.List;

/** How incidents of this type were solved before, most used solution first. */
public record Past(int total, int notRecorded, List<PastItem> items) {}
