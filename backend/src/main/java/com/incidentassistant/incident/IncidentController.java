package com.incidentassistant.incident;

import com.incidentassistant.error.NotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    /** Ticket number query mein hai, path mein nahi, kyunki usme "/" ho sakta hai. */
    @GetMapping("/incidents/detail")
    IncidentDetail detail(@RequestParam String ticketNo) {
        return incidents.closed(ticketNo).orElseThrow(NotFoundException::new);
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
