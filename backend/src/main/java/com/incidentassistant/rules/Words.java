package com.incidentassistant.rules;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Arrays;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** A list of single words from the rules file. */
public final class Words implements Predicate<String> {
    private final Set<String> all;
    private final Pattern anyOfThem;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Words(String separatedBySpaces) {
        if (separatedBySpaces == null || separatedBySpaces.isBlank())
            throw new IllegalArgumentException("A list needs at least one word.");
        String[] words = separatedBySpaces.strip().split("\\s+");
        all = Set.copyOf(Arrays.asList(words));
        anyOfThem = Pattern.compile(
                "\\b(?:" + Arrays.stream(words).map(Pattern::quote).collect(Collectors.joining("|")) + ")\\b");
    }

    public boolean contains(String word) {
        return all.contains(word);
    }

    /** line: in lower case. */
    public boolean foundIn(String line) {
        return anyOfThem.matcher(line).find();
    }

    /** The same as contains, for streams. */
    @Override
    public boolean test(String word) {
        return contains(word);
    }
}
