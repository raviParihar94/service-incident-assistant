package com.incidentassistant.chat;

import com.incidentassistant.ai.StepRewriter;
import com.incidentassistant.error.NotFoundException;
import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.Step;
import com.incidentassistant.security.Viewer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Adds a simpler version after the approved explanation is shown. The AI can take a few seconds,
 * so no database lock is held meanwhile. The answer is dropped if the user has moved on.
 */
@Service
class SimpleWordsService {
    private final ConversationRepository conversations;
    private final CurrentFix currentFix;
    private final StepRewriter rewriter;
    private final ChatViewBuilder views;
    private final TransactionTemplate transaction;

    SimpleWordsService(
            ConversationRepository conversations,
            CurrentFix currentFix,
            StepRewriter rewriter,
            ChatViewBuilder views,
            PlatformTransactionManager transactions) {
        this.conversations = conversations;
        this.currentFix = currentFix;
        this.rewriter = rewriter;
        this.views = views;
        this.transaction = new TransactionTemplate(transactions);
    }

    /** The browser asks after every explanation, also when this is switched off. */
    boolean isAvailable() {
        return rewriter.enabled();
    }

    Optional<ChatView> addSimpleWords(Viewer viewer, UUID id) {
        Conversation c = conversations.find(id, viewer).orElseThrow(NotFoundException::new);
        List<Message> before = conversations.messages(id);
        Optional<Fix> fix = before.getLast().isExplanation() ? currentFix.of(c) : Optional.empty();
        if (fix.isEmpty()) return Optional.empty();
        Step step = fix.get().step(c.currentStep);
        return rewriter.rewrite(step.instruction(), step.explanation(), lastQuestion(before))
                .filter(text ->
                        Boolean.TRUE.equals(transaction.execute(status -> saveIfStillThere(viewer, id, before, text))))
                .map(text -> views.build(c));
    }

    private boolean saveIfStillThere(Viewer viewer, UUID id, List<Message> before, String text) {
        conversations.findAndLock(id, viewer).orElseThrow(NotFoundException::new);
        if (conversations.messages(id).size() != before.size()) return false;
        conversations.add(id, Message.ai(text, before.getLast().buttons()), rewriter.modelName());
        return true;
    }

    /** What the user asked in their own words, or null if they only pressed the button. */
    private static String lastQuestion(List<Message> messages) {
        return messages.reversed().stream()
                .filter(Message::fromUser)
                .findFirst()
                .map(Message::text)
                .filter(text -> !text.equals(Button.EXPLAIN_MORE.label()))
                .orElse(null);
    }
}
