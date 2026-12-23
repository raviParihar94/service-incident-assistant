package com.incidentassistant.chat;

import com.incidentassistant.incident.SimilarIncident;
import java.util.List;
import java.util.UUID;

record ChatView(UUID id, State state, List<Message> messages, List<SimilarIncident> matches, Solution solution) {}
