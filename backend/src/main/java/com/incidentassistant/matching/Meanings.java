package com.incidentassistant.matching;

import java.util.List;

/** problems: jinka approved fix hai. noFixTypes: purane tickets ke type jinka fix abhi nahi hai. Dono sabse kareeb pehle. */
record Meanings(List<Candidate> problems, List<TypeCandidate> noFixTypes) {
    record TypeCandidate(long categoryId, String type, double score) {}
}
