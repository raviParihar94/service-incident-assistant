package com.incidentassistant.quality;

import java.util.List;

/** latest null ho to abhi tak jaanch nahi chali. */
record AccuracyPage(AccuracyReport latest, List<PastRun> history, LiveUse live) {}
