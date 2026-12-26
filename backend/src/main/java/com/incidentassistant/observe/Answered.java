package com.incidentassistant.observe;

import com.incidentassistant.incident.SimilarIncident;
import java.util.List;
import java.util.UUID;

/** question: as the chat shows it, such as the label of a button. text: everything the bot said. */
public record Answered(UUID conversationId, String question, String text, Details details) {
    /** The user moved on, or the answer of the AI could not be trusted. */
    public static Answered nothing(UUID conversationId) {
        return new Answered(conversationId, null, null, null);
    }

    /** incidents: the closest ones, with their similarity in percent. */
    public record Details(
            String state, String problem, String type, String match, List<String> options, List<Incident> incidents) {}

    public record Incident(String ticketNo, String title, String type, int similarity) {
        public static Incident of(SimilarIncident incident) {
            return new Incident(incident.ticketNo(), incident.title(), incident.type(), incident.similarity());
        }
    }
}
