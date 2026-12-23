package com.incidentassistant.matching;

import java.util.List;

/** problems: have an approved fix. noFixTypes: types of past tickets without a fix. Both closest first. */
record Meanings(List<Candidate> problems, List<TypeCandidate> noFixTypes) {
    record TypeCandidate(long categoryId, String type, double score) {}
}
