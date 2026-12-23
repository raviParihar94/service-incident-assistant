package com.incidentassistant.matching;

import com.incidentassistant.fix.Fix;
import java.util.List;

/** Sawaal ka matlab kitna pakka samjha gaya. */
public sealed interface MatchResult {
    /** Sawaal mein jaana hua error code tha. */
    record ErrorCode(Fix fix) implements MatchResult {}

    /** Ek problem saaf sabse aage hai. */
    record Clear(String problem) implements MatchResult {}

    /** Pakka nahi: user in mein se chunega, sabse kareeb pehle. */
    record Choices(List<String> problems) implements MatchResult {}

    /** Problem ka type pata hai, par uska approved fix nahi hai. */
    record NoFix(long categoryId, String type) implements MatchResult {}

    record Unknown() implements MatchResult {}
}
