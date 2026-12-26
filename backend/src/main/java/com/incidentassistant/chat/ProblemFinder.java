package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.incident.IncidentRepository;
import com.incidentassistant.incident.Past;
import com.incidentassistant.matching.Choice;
import com.incidentassistant.matching.MatchResult;
import com.incidentassistant.matching.ProblemMatcher;
import com.incidentassistant.text.TextNormalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Gets from a problem to the right fix. Asks for the problem or the screen if needed, then starts the steps. */
@Component
class ProblemFinder {
    private static final int ENOUGH_AGREEMENT = 3;
    private static final String NOT_SURE = "unsure";

    private final ConversationRepository conversations;
    private final ProblemMatcher matcher;
    private final FixRepository fixes;
    private final IncidentRepository incidents;
    private final TextNormalizer normalizer;
    private final StepGuide guide;
    private final Escalation escalation;

    ProblemFinder(
            ConversationRepository conversations,
            ProblemMatcher matcher,
            FixRepository fixes,
            IncidentRepository incidents,
            TextNormalizer normalizer,
            StepGuide guide,
            Escalation escalation) {
        this.conversations = conversations;
        this.matcher = matcher;
        this.fixes = fixes;
        this.incidents = incidents;
        this.normalizer = normalizer;
        this.guide = guide;
        this.escalation = escalation;
    }

    void find(Conversation c, String text) {
        String earlier = c.misses > 0 ? c.problemText : null;
        c.startProblem(text);
        switch (matcher.match(text, c.internal())) {
            case MatchResult.ErrorCode(Fix fix) -> {
                c.misses = 0;
                c.errorCode = fix.errorCode();
                c.confidence = "HIGH";
                showPast(c, fix);
                guide.begin(c, fix);
            }
            case MatchResult.Clear(String problem) -> {
                c.misses = 0;
                choose(c, problem);
                c.confidence = agrees(c) ? "HIGH" : "MEDIUM";
            }
            case MatchResult.Choices(List<Choice> options) -> {
                c.misses = 0;
                askProblem(c, options);
            }
            case MatchResult.NoFix(long categoryId, String type) -> noFix(c, categoryId, type);
            case MatchResult.Unknown() -> notUnderstood(c, earlier);
        }
    }

    /** The problem is known. If it can happen on more than one screen, asks which one. */
    void choose(Conversation c, String problem) {
        List<Fix> found = fixes.approvedFor(problem, c.internal());
        if (found.isEmpty()) {
            guide.fixChanged(c);
            return;
        }
        showPast(c, found.getFirst());
        Optional<Fix> known = found.size() == 1 ? Optional.of(found.getFirst()) : onKnownScreen(c, problem, found);
        known.ifPresentOrElse(fix -> guide.begin(c, fix), () -> askScreen(c, found));
    }

    /** The user selected a type of incident that has no fix yet. */
    void chooseType(Conversation c, long categoryId) {
        noFix(c, categoryId, incidents.typeName(categoryId));
    }

    void chooseScreen(Conversation c, String fixId) {
        List<Fix> found = fixes.approvedFor(c.problem, c.internal());
        boolean unsure = fixId.equals(NOT_SURE);
        Optional<Fix> fix = found.stream()
                .filter(f -> unsure || String.valueOf(f.id()).equals(fixId))
                .findFirst();
        if (fix.isEmpty()) {
            guide.fixChanged(c);
            return;
        }
        c.screenSure = !unsure;
        if (unsure)
            say(
                    c,
                    Message.bot("No problem. We will start with the most common screen: "
                            + fix.get().screen() + "."));
        guide.begin(c, fix.get());
    }

    private void askProblem(Conversation c, List<Choice> options) {
        c.state = State.CHOOSING;
        c.confidence = "LOW";
        List<Button> buttons = new ArrayList<>(options.stream()
                .map(o -> new Button(o.label(), o.hasFix() ? "pick:" + o.label() : "type:" + o.typeWithoutFix()))
                .toList());
        buttons.add(new Button("None of these", "none"));
        say(c, Message.bot("I want to be sure. Which one is closest to your problem?", buttons));
    }

    private void askScreen(Conversation c, List<Fix> found) {
        c.state = State.COLLECTING;
        List<Button> buttons = new ArrayList<>(
                found.stream().map(f -> new Button(f.screen(), "scr:" + f.id())).toList());
        buttons.add(new Button("Not sure", "scr:" + NOT_SURE));
        say(c, Message.bot("Which screen are you on?", buttons));
    }

    /** Better than wrong steps: say there is no fix, write a ticket and show past incidents of the same type. */
    private void noFix(Conversation c, long categoryId, String type) {
        c.misses = 0;
        c.categoryId = categoryId;
        escalation.escalate(
                c,
                "There is no approved fix for this yet. I have written a ticket for the support team."
                        + " You can see how similar incidents were solved before.",
                type);
    }

    /** earlier: the message before this one, if it was not understood either. The support team needs both. */
    private void notUnderstood(Conversation c, String earlier) {
        if (earlier != null) c.problemText = earlier + ". " + c.problemText;
        c.state = State.NEW;
        c.misses++;
        if (c.misses > 1)
            escalation.escalate(
                    c, "Sorry, I still could not understand. I have written a ticket for the support team.");
        else
            say(
                    c,
                    Message.bot(
                            "Sorry, I did not understand. Please type the screen name and the error message you see."));
    }

    /**
     * The user named the screen or came from a help link. A screen name that is part of the problem name does not
     * count.
     */
    private Optional<Fix> onKnownScreen(Conversation c, String problem, List<Fix> found) {
        String text = normalizer.normalize(c.problemText);
        List<String> ownWords = new ArrayList<>(List.of(normalizer.normalize(problem)));
        found.forEach(f -> f.phrases().forEach(p -> ownWords.add(normalizer.normalize(p))));
        return found.stream()
                .filter(f -> {
                    String screen = normalizer.normalize(f.screen());
                    return text.contains(screen) && ownWords.stream().noneMatch(own -> own.contains(screen));
                })
                .findFirst()
                .or(() -> found.stream()
                        .filter(f -> Objects.equals(f.screenId(), c.helpScreenId))
                        .findFirst());
    }

    private void showPast(Conversation c, Fix fix) {
        c.problemIs(fix);
        Past past = incidents.past(fix.categoryId());
        if (past.total() > 0) say(c, Message.past(past));
    }

    private boolean agrees(Conversation c) {
        return c.categoryId != null
                && incidents.agreement(normalizer.normalize(c.problemText), c.categoryId) >= ENOUGH_AGREEMENT;
    }

    private void say(Conversation c, Message message) {
        conversations.add(c.id, message);
    }
}
