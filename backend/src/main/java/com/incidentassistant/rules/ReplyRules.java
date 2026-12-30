package com.incidentassistant.rules;

/** What the words of a typed reply say. The rules file explains each list. */
public record ReplyRules(
        Words fillers,
        Words supportTeam,
        Words asksForSupport,
        Words earlier,
        Sentences earlierSentences,
        Words moves,
        Words agree,
        Words refuse,
        Words not,
        Words works,
        Words workDone,
        Words worksMaybe,
        Words confirms,
        Words afterNot,
        Words trouble,
        Words still,
        Words again,
        Sentences troubleIsOver,
        Words notAboutTheResult,
        Sentences stillBusy,
        Sentences notSame,
        Sentences onlyPolite,
        Words asksForExplanation,
        Sentences unsure,
        double sameButton) {
    public ReplyRules {
        SearchRules.checkLimit("same-button", sameButton);
    }
}
