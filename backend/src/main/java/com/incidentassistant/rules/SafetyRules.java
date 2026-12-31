package com.incidentassistant.rules;

import java.util.List;

/** Messages that are no software problem, and what the bot says instead. */
public record SafetyRules(
        Danger danger, Request request, Secret secret, PrivateData privateData, Tax tax, Insult insult) {
    public SafetyRules {
        List<String> answers =
                List.of(danger.answer(), secret.answer(), privateData.answer(), tax.answer(), insult.answer());
        if (answers.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Every rule for safety needs an answer.");
    }

    public record Danger(
            String answer,
            Sentences always,
            Words words,
            Sentences sentences,
            Sentences body,
            Words damage,
            Words aboutSoftware) {}

    public record Request(Words asks, Words ownWork) {}

    public record Secret(String answer, Words words) {}

    public record PrivateData(String answer, Words person, Words data, Words onPaper) {}

    public record Tax(String answer, Sentences sentences) {}

    public record Insult(String answer, Sentences sentences, Words harmless) {}
}
