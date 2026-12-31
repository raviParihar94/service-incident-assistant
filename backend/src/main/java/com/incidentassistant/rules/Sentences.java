package com.incidentassistant.rules;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** A list of sentences from the rules file. They may contain choices such as (a|b). Only whole words count. */
public final class Sentences {
    private final Pattern anyOfThem;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Sentences(List<String> sentences) {
        if (sentences == null || sentences.isEmpty())
            throw new IllegalArgumentException("A list needs at least one sentence.");
        sentences.forEach(Sentences::check);
        anyOfThem = wholeWords(String.join("|", sentences));
    }

    private static void check(String sentence) {
        try {
            if (sentence == null || Pattern.compile(sentence).matcher("").matches())
                throw new IllegalArgumentException("This sentence would fit every message: " + sentence);
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("This sentence has a mistake: " + sentence, e);
        }
    }

    private static Pattern wholeWords(String sentences) {
        return Pattern.compile("\\b(?:" + sentences + ")\\b", Pattern.CASE_INSENSITIVE);
    }

    public boolean foundIn(String line) {
        return anyOfThem.matcher(line).find();
    }

    public boolean startOf(String line) {
        return anyOfThem.matcher(line).lookingAt();
    }

    public String removeFrom(String line) {
        Matcher found = anyOfThem.matcher(line);
        return found.replaceAll(" ");
    }
}
