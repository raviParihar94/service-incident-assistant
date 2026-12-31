package com.incidentassistant.rules;

/** Limits for finding a problem. The rules file explains each one. */
public record SearchRules(Words fillers, Limits limits) {
    public record Limits(
            double clear,
            double clearGap,
            double someWords,
            double manyWords,
            double newProblem,
            double sameMeaning,
            double sameType,
            double typeGap,
            double knownType,
            double optionGap,
            double fixGap,
            double incidentShown) {
        public Limits {
            checkLimit("clear", clear);
            checkLimit("clear-gap", clearGap);
            checkLimit("some-words", someWords);
            checkLimit("many-words", manyWords);
            checkLimit("new-problem", newProblem);
            checkLimit("same-meaning", sameMeaning);
            checkLimit("same-type", sameType);
            checkLimit("type-gap", typeGap);
            checkLimit("known-type", knownType);
            checkLimit("option-gap", optionGap);
            checkLimit("fix-gap", fixGap);
            checkLimit("incident-shown", incidentShown);
        }
    }

    static void checkLimit(String name, double value) {
        if (!(value >= 0 && value <= 1))
            throw new IllegalArgumentException(name + " has to be from 0 to 1, but is " + value + ".");
    }
}
