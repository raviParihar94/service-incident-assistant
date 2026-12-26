package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.incident.IncidentRepository;
import com.incidentassistant.incident.SimilarIncident;
import com.incidentassistant.matching.SimilarIncidents;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Prepares a conversation for the screen: messages, solution and similar incidents. */
@Component
class ChatViewBuilder {
    private final ConversationRepository conversations;
    private final IncidentRepository incidents;
    private final SimilarIncidents closest;
    private final CurrentFix currentFix;

    ChatViewBuilder(
            ConversationRepository conversations,
            IncidentRepository incidents,
            SimilarIncidents closest,
            CurrentFix currentFix) {
        this.conversations = conversations;
        this.incidents = incidents;
        this.closest = closest;
        this.currentFix = currentFix;
    }

    ChatView build(Conversation c) {
        List<SimilarIncident> similar = c.problemText == null ? List.of() : closest.find(c.problemText, c.categoryId);
        return new ChatView(c.id, c.state, conversations.messages(c.id), similar, solution(c));
    }

    private Solution solution(Conversation c) {
        if (c.problem == null || c.categoryId == null) return null;
        Optional<Fix> fix = currentFix.of(c);
        List<SolutionStep> steps = fix.map(Fix::steps).orElse(List.of()).stream()
                .map(s -> new SolutionStep(s.no(), s.instruction(), c.progressOf(s.no(), s.instruction())))
                .toList();
        return new Solution(
                c.problem,
                incidents.typeName(c.categoryId),
                c.confidence,
                incidents.past(c.categoryId).total(),
                fix.map(Fix::likelyCause).orElse(null),
                fix.map(Fix::checklist).orElse(null),
                steps);
    }
}
