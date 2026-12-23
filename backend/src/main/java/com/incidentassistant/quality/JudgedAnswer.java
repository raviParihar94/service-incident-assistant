package com.incidentassistant.quality;

import java.util.List;

/** answered: bot ne kya diya. relevance: sabse kareeb 5 incidents mein se kitne percent sahi type ke the, fix na ho to null. */
record JudgedAnswer(String question, String expected, List<String> answered, Outcome outcome, Integer relevance) {}
