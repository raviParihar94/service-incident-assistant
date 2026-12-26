package com.incidentassistant.quality;

import java.util.List;

/**
 * answered: what the bot gave.
 * relevance: context relevance, percent of the 5 closest incidents with the right type, null if there is no fix.
 * answerRelevance: null in checks saved before it was measured.
 */
record JudgedAnswer(
        String question,
        String expected,
        List<String> answered,
        Outcome outcome,
        Integer relevance,
        Integer answerRelevance) {}
