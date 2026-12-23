package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Makes sure nobody follows an old step after the fix was changed or deleted during the chat. */
@Component
class CurrentFix {
    private final FixRepository fixes;

    CurrentFix(FixRepository fixes) {
        this.fixes = fixes;
    }

    Optional<Fix> of(Conversation c) {
        if (c.fixId == null) return Optional.empty();
        return fixes.find(c.fixId).filter(f -> f.usableBy(c.internal()) && Objects.equals(f.version(), c.fixVersion));
    }
}
