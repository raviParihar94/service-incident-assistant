package com.incidentassistant.security;

import java.util.Arrays;
import org.springframework.security.core.Authentication;

/** Abhi kaun dekh raha hai. Dealer ko andar wale (INTERNAL) fix nahi dikhte. */
public record Viewer(String name, Role role) {
    public static Viewer of(Authentication who) {
        Role role = Arrays.stream(Role.values())
            .filter(r -> who.getAuthorities().stream().anyMatch(a -> ("ROLE_" + r).equals(a.getAuthority())))
            .findFirst().orElse(Role.DEALER);
        return new Viewer(who.getName(), role);
    }

    public boolean internal() {
        return role != Role.DEALER;
    }
}
