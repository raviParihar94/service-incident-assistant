package com.incidentassistant.incident;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class IncidentController {
    private final IncidentRepository incidents;

    IncidentController(IncidentRepository incidents) {
        this.incidents = incidents;
    }

    @GetMapping("/stats")
    Stats stats() {
        return incidents.stats();
    }

    @GetMapping("/common-questions")
    List<String> commonQuestions() {
        return incidents.commonQuestions();
    }

    @GetMapping("/admin/top-incidents")
    List<TopIncident> top() {
        return incidents.top();
    }
}
