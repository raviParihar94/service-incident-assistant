package com.incidentassistant.matching;

/** A known problem and how closely it matches the question (0 to 1). */
record Candidate(String problem, double score) {}
