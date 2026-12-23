package com.incidentassistant.matching;

import com.incidentassistant.fix.Fix;
import java.util.List;

/** How sure we are about what the question means. */
public sealed interface MatchResult {
    /** The question contained a known error code. */
    record ErrorCode(Fix fix) implements MatchResult {}

    /** One problem is clearly ahead. */
    record Clear(String problem) implements MatchResult {}

    /** Not sure: the user chooses from these, closest first. */
    record Choices(List<String> problems) implements MatchResult {}

    /** The type is known, but it has no approved fix. */
    record NoFix(long categoryId, String type) implements MatchResult {}

    record Unknown() implements MatchResult {}
}
