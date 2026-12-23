package com.incidentassistant.quality;

import java.util.List;

/** latest is null when no check has run yet. */
record AccuracyPage(AccuracyReport latest, List<PastRun> history, LiveUse live) {}
