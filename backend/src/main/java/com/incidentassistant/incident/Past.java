package com.incidentassistant.incident;

import java.util.List;

/** Is type ke incidents pehle kaise theek hue, sabse zyada chalne wala solution pehle. */
public record Past(int total, int notRecorded, List<PastItem> items) {}
