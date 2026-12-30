package com.incidentassistant.guard;

import java.util.Optional;

/** concern: empty for a normal message. text: the message without insults. */
public record GuardResult(Optional<Concern> concern, String text) {}
