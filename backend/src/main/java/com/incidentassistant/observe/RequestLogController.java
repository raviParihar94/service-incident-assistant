package com.incidentassistant.observe;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/requests")
class RequestLogController {
    private final RequestLogRepository log;

    RequestLogController(RequestLogRepository log) {
        this.log = log;
    }

    /** before: the id of the oldest request that is already on the screen. */
    @GetMapping
    RequestPage page(@RequestParam(defaultValue = "" + Long.MAX_VALUE) long before) {
        return new RequestPage(log.summary(), log.before(before));
    }
}
