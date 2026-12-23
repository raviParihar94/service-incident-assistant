package com.incidentassistant.chat;

import com.incidentassistant.error.InvalidRequestException;
import com.incidentassistant.error.NotFoundException;
import com.incidentassistant.error.OutdatedActionException;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.matching.ProblemMatcher;
import com.incidentassistant.security.Viewer;
import com.incidentassistant.text.PersonalData;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Receives a message and passes it to the right part. ProblemFinder and StepGuide do the real work. */
@Service
class ChatService {
    /** Text typed in the middle of a question counts as a new problem when it matches at least this much. */
    private static final double NEW_PROBLEM = 0.6;

    private final ConversationRepository conversations;
    private final FixRepository fixes;
    private final ProblemMatcher matcher;
    private final ReplyReader replies;
    private final ProblemFinder finder;
    private final StepGuide guide;
    private final Escalation escalation;
    private final ChatViewBuilder views;

    ChatService(ConversationRepository conversations, FixRepository fixes, ProblemMatcher matcher, ReplyReader replies,
                ProblemFinder finder, StepGuide guide, Escalation escalation, ChatViewBuilder views) {
        this.conversations = conversations;
        this.fixes = fixes;
        this.matcher = matcher;
        this.replies = replies;
        this.finder = finder;
        this.guide = guide;
        this.escalation = escalation;
        this.views = views;
    }

    List<RecentQuestion> recent(Viewer viewer) {
        return conversations.recent(viewer.name());
    }

    @Transactional
    ChatView start(Viewer viewer, String screenCode) {
        Long screen = screenCode == null || screenCode.isBlank() ? null : fixes.screenId(screenCode).orElse(null);
        UUID id = conversations.create(viewer.name(), screen);
        conversations.add(id, Message.bot("Hello. Please tell me your problem in simple words. If you see an error, type it also."));
        return view(viewer, id);
    }

    @Transactional(readOnly = true)
    ChatView view(Viewer viewer, UUID id) {
        return views.build(conversations.find(id, viewer).orElseThrow(NotFoundException::new));
    }

    @Transactional
    ChatView send(Viewer viewer, UUID id, SendRequest request) {
        Conversation c = conversations.findAndLock(id, viewer).orElseThrow(NotFoundException::new);
        List<Button> buttons = conversations.messages(id).getLast().buttons();
        if (request.action() != null) {
            Button pressed = buttons.stream().filter(b -> b.action().equals(request.action())).findFirst()
                .orElseThrow(() -> new OutdatedActionException("This button is no longer active."));
            press(c, pressed.label(), pressed.action());
        } else {
            String text = PersonalData.mask(request.text());
            if (text == null || text.isBlank()) throw new InvalidRequestException("Type a message.");
            type(c, text, buttons);
        }
        conversations.save(c);
        return views.build(c);
    }

    private void type(Conversation c, String text, List<Button> buttons) {
        Optional<Button> meant = replies.read(c.state, text, buttons);
        if (meant.isPresent()) {
            press(c, text, meant.get().action());
            return;
        }
        conversations.add(c.id, Message.user(text));
        if (waitsForButton(c, buttons) && !matcher.looksLikeProblem(text, c.internal(), NEW_PROBLEM))
            conversations.add(c.id, Message.bot("Sorry, I did not understand. Please select one of these.", buttons));
        else finder.find(c, text);
    }

    private static boolean waitsForButton(Conversation c, List<Button> buttons) {
        return !buttons.isEmpty() && c.state != State.CHOOSING && c.state != State.RESOLVED;
    }

    private void press(Conversation c, String label, String action) {
        conversations.add(c.id, Message.user(label));
        String value = action.substring(action.indexOf(':') + 1);
        switch (action.split(":", 2)[0]) {
            case "pick" -> finder.choose(c, value);
            case "scr" -> finder.chooseScreen(c, value);
            case "opt" -> guide.answer(c, label, Integer.parseInt(value));
            case "more" -> guide.explain(c);
            case "none" -> escalation.escalate(c);
            case "rate" -> {
                conversations.saveFeedback(c.id, value.equals("yes"));
                conversations.add(c.id, Message.bot("Thank you. Type a new problem any time."));
            }
            default -> throw new IllegalStateException(action);
        }
    }
}
