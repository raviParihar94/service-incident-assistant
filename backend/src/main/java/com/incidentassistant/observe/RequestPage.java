package com.incidentassistant.observe;

import java.util.List;

/** requests: newest first. */
record RequestPage(RequestSummary summary, List<LoggedRequest> requests) {}
