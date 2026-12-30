package com.incidentassistant.rules;

/** Words that tell whether a closing note says what was done. */
public record ClosingNoteRules(Words closingTalk, Words completeActions) {}
