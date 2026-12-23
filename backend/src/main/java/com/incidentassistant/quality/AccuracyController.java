package com.incidentassistant.quality;

import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/accuracy")
class AccuracyController {
    private final AccuracyService accuracy;

    AccuracyController(AccuracyService accuracy) {
        this.accuracy = accuracy;
    }

    @GetMapping
    AccuracyPage page() {
        return accuracy.page();
    }

    @PostMapping
    AccuracyReport run(Principal user) {
        return accuracy.runAndSave(user.getName());
    }
}
