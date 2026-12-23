package com.incidentassistant.security;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ProfileController {
    @GetMapping("/api/me")
    Viewer me(Authentication who) {
        return Viewer.of(who);
    }
}
