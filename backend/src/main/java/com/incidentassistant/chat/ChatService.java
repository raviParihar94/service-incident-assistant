package com.incidentassistant.chat;

import com.incidentassistant.error.InvalidRequestException;
import com.incidentassistant.error.NotFoundException;
import com.incidentassistant.error.OutdatedActionException;
import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.matching.MatchResult;
import com.incidentassistant.matching.ProblemMatcher;
import com.incidentassistant.security.Viewer;
import com.incidentassistant.text.PersonalData;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Receives a message and passes it to the right part. ProblemFinder and StepGuide do the real work. */
@Service
class ChatService {
    /** Text typed in the middle of a question counts as a new problem when it matches at least this much. */
    private static final double NEW_PROBLEM = 0.6;

    private static final List<Button> NEW_OR_NOT =
            List.of(new Button("Yes, new problem", "new:yes"), new Button("No, continue", "new:no"));

    private final ConversationRepository conversations;
    private final FixRepository fixes;
    private final ProblemMatcher matcher;
    private final ReplyReader replies;
    private final ProblemFinder finder;
    private final StepGuide guide;
    private final Escalation escalation;
    private final ChatViewBuilder views;

    ChatService(
            ConversationRepository conversations,
            FixRepository fixes,
            ProblemMatcher matcher,
            ReplyReader replies,
            ProblemFinder finder,
            StepGuide guide,
            Escalation escalation,
            ChatViewBuilder views) {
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
            type(c, text, buttons);
        }
        conversations.save(c);
        return views.build(c);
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
        boolean waiting = waitsForButton(c, buttons);
        // "receipt not printing" is no answer to "Did it work?" when the running problem is the IRN
        if (question.isPresent()
                && ReplyMeaning.namesSomethingElse(text, question.get().about())
                && startsOtherProblem(c, text)) return;
        Optional<Button> meant = question.isPresent()
                ? replies.read(question.get(), text, buttons)
                : replies.read(c.state, text, buttons);
        if (meant.isPresent()) {
            press(c, text, meant.get().action());
            return;
        }
        if (waiting && question.isEmpty() && startsOtherProblem(c, text)) return;
        conversations.add(c.id, Message.user(text));
        String running = c.state == State.GUIDING ? c.problem : null; // repeating it must not start the steps again
        if (waiting && !matcher.looksLikeNewProblem(text, running, c.internal(), NEW_PROBLEM))
            conversations.add(c.id, Message.bot("Sorry, I did not understand. Please select one of these.", buttons));
        else finder.find(c, text);
    }

    /** A problem with a fix starts at once. For one without a fix the bot asks first, because the running steps would be lost. */
    private boolean startsOtherProblem(Conversation c, String text) {
        switch (matcher.match(text, c.internal())) {
            case MatchResult.ErrorCode(Fix fix)
            when !fix.problem().equals(c.problem) -> {
                conversations.add(c.id, Message.user(text));
                finder.find(c, text);
            }
            case MatchResult.Clear(String problem)
            when !problem.equals(c.problem) -> {
                conversations.add(c.id, Message.user(text));
                finder.find(c, text);
            }
            case MatchResult.NoFix(long categoryId, String type)
            when !Objects.equals(categoryId, c.categoryId) -> {
                conversations.add(c.id, Message.user(text));
                conversations.add(
                        c.id,
                        Message.bot(
                                "This looks like a new problem (" + type + "). Do you want to leave the current one?",
                                NEW_OR_NOT));
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void support(Conversation c, String text) {
        conversations.add(c.id, Message.user(text));
        if (c.problemText == null)
            conversations.add(
                    c.id,
                    Message.bot(
                            "Please type your problem first. If I cannot solve it, I will write a ticket for the support team."));
        else escalation.escalate(c);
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

    private void leaveOrContinue(Conversation c, boolean leave, List<Message> before) {
        if (leave) {
            finder.find(
                    c,
                    before.stream().filter(Message::fromUser).toList().getLast().text());
            return;
        }
        List<Button> running = before.stream()
                .map(Message::buttons)
                .filter(b -> !b.isEmpty() && !b.equals(NEW_OR_NOT))
                .toList()
                .getLast();
        conversations.add(
                c.id, Message.bot("OK, we continue with the current problem. Please select one of these.", running));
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
            case "new" -> leaveOrContinue(c, value.equals("yes"), before);
            case "none" -> escalation.escalate(c);
            case "rate" -> {
                conversations.saveFeedback(c.id, value.equals("yes"));
                conversations.add(c.id, Message.bot("Thank you. Type a new problem any time."));
            }
            default -> throw new IllegalStateException(action);
        }
    }
}
