package com.incidentassistant.matching;

/** One option for the user: a problem with an approved fix, or a type of incident that has no fix yet. */
public record Choice(String label, Long typeWithoutFix) {
    static Choice problem(String name) {
        return new Choice(name, null);
    }

    static Choice type(long categoryId, String name) {
        return new Choice(name, categoryId);
    }

    public boolean hasFix() {
        return typeWithoutFix == null;
    }
}
