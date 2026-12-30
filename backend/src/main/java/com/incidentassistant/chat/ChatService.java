package com.incidentassistant.chat;

import com.incidentassistant.error.InvalidRequestException;
import com.incidentassistant.error.NotFoundException;
import com.incidentassistant.error.OutdatedActionException;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.guard.Concern;
import com.incidentassistant.guard.GuardResult;
import com.incidentassistant.guard.MessageGuard;
import com.incidentassistant.security.Viewer;
import com.incidentassistant.text.PersonalData;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Receives a message and passes it to the right part. ProblemFinder and StepGuide do the real work. */
@Service
class ChatService {
    private static final Button EVERYBODY_IS_SAFE = new Button("Everybody is safe, continue", "safe");

    private final ConversationRepository conversations;
    private final FixRepository fixes;
    private final OtherProblem otherProblem;
    private final ReplyReader replies;
    private final ProblemFinder finder;
    private final StepGuide guide;
    private final Escalation escalation;
    private final ChatViewBuilder views;

    ChatService(
            ConversationRepository conversations,
            FixRepository fixes,
            OtherProblem otherProblem,
            ReplyReader replies,
            ProblemFinder finder,
            StepGuide guide,
            Escalation escalation,
            ChatViewBuilder views) {
        this.conversations = conversations;
        this.fixes = fixes;
        this.otherProblem = otherProblem;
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
        Long screen = screenCode == null || screenCode.isBlank()
                ? null
                : fixes.screenId(screenCode).orElse(null);
        UUID id = conversations.create(viewer.name(), screen);
        conversations.add(
                id,
                Message.bot("Hello. Please tell me your problem in simple words. If you see an error, type it also."));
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
            Button pressed = buttons.stream()
                    .filter(b -> b.action().equals(request.action()))
                    .findFirst()
                    .orElseThrow(() -> new OutdatedActionException("This button is no longer active."));
            press(c, pressed.label(), pressed.action());
        } else {
            String text = PersonalData.mask(request.text());
            if (text == null || text.isBlank()) throw new InvalidRequestException("Type a message.");
            guard(c, text, buttons);
        }
        conversations.save(c);
        return views.build(c);
    }

    /** Danger, secrets and insults are no software problems. The running fix stays as it is. */
    private void guard(Conversation c, String text, List<Button> buttons) {
        GuardResult checked = MessageGuard.check(text);
        if (checked.concern().isEmpty()) {
            type(c, checked.text(), buttons);
            return;
        }
        Concern concern = checked.concern().get();
        List<Button> next = new ArrayList<>(buttons);
        if (concern == Concern.DANGER && !next.contains(EVERYBODY_IS_SAFE)) next.add(EVERYBODY_IS_SAFE);
        // After danger the user can go on with this text, so it is kept without insults
        conversations.add(c.id, Message.user(concern == Concern.DANGER ? checked.text() : text));
        conversations.add(c.id, Message.bot(concern.reply(), next));
    }

    private void type(Conversation c, String text, List<Button> buttons) {
        if (c.state == State.RESOLVED || c.state == State.ESCALATED) {
            answerOrFind(c, text, buttons);
            return;
        }
        switch (ReplyMeaning.of(text, "")) {
            case SUPPORT -> support(c, text);
            case BACK -> back(c, text, buttons);
            default -> answerOrFind(c, text, buttons);
        }
    }

    private void answerOrFind(Conversation c, String text, List<Button> buttons) {
        Optional<ResultQuestion> question = guide.resultQuestion(c).filter(q -> buttons.contains(q.solved()));
        // "receipt not printing" is no answer to "Did it work?" when the running problem is the IRN
        boolean checkFirst = question.filter(q -> ReplyMeaning.namesSomethingElse(text, q.about()))
                .isPresent();
        if (checkFirst && otherProblem.starts(c, text)) return;
        Optional<Button> meant =
                question.map(q -> replies.read(q, text, buttons)).orElseGet(() -> replies.read(c.state, text, buttons));
        if (meant.isPresent()) press(c, text, meant.get().action());
        else if (question.isPresent() || !waitsForButton(c, buttons) || !otherProblem.starts(c, text))
            findOrAskAgain(c, text, buttons);
    }

    private void findOrAskAgain(Conversation c, String text, List<Button> buttons) {
        conversations.add(c.id, Message.user(text));
        if (waitsForButton(c, buttons) && !otherProblem.isLikely(c, text))
            conversations.add(c.id, Message.bot("Sorry, I did not understand. Please select one of these.", buttons));
        else finder.find(c, text);
    }

    private void support(Conversation c, String text) {
        conversations.add(c.id, Message.user(text));
        if (c.problemText == null)
            conversations.add(
                    c.id,
                    Message.bot("I cannot connect you to a person. Please type your problem first."
                            + " If I cannot solve it, please raise a ticket with the support team."));
        else escalation.escalate(c, "I cannot connect you to a person.");
    }

    private void back(Conversation c, String text, List<Button> buttons) {
        conversations.add(c.id, Message.user(text));
        if (c.state == State.GUIDING) guide.back(c);
        else
            conversations.add(
                    c.id,
                    Message.bot(
                            "There is no earlier step. Please type your problem again"
                                    + (buttons.isEmpty() ? "." : ", or select one of these."),
                            buttons));
    }

    private static boolean waitsForButton(Conversation c, List<Button> buttons) {
        return !buttons.isEmpty() && c.state != State.CHOOSING && c.state != State.RESOLVED;
    }

    private void press(Conversation c, String label, String action) {
        List<Message> before = conversations.messages(c.id);
        conversations.add(c.id, Message.user(label));
        String value = action.substring(action.indexOf(':') + 1);
        switch (action.split(":", 2)[0]) {
            case "pick" -> finder.choose(c, value);
            case "type" -> finder.chooseType(c, Long.parseLong(value));
            case "scr" -> finder.chooseScreen(c, value);
            case "opt" -> guide.answer(c, label, Integer.parseInt(value));
            case "more" -> guide.explain(c);
            case "new" -> otherProblem.leaveOrContinue(c, value.equals("yes"), before);
            case "safe" -> finder.find(c, OtherProblem.lastTyped(before));
            case "none" -> escalation.escalate(c);
            case "rate" -> {
                conversations.saveFeedback(c.id, value.equals("yes"));
                conversations.add(c.id, Message.bot("Thank you. Type a new problem any time."));
            }
            default -> throw new IllegalStateException(action);
        }
    }
}
