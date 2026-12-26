package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.Option;
import com.incidentassistant.fix.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import org.springframework.stereotype.Component;

/** Guides the user through the steps of an approved fix, one at a time. */
@Component
class StepGuide {
    private final ConversationRepository conversations;
    private final CurrentFix currentFix;
    private final Escalation escalation;

    StepGuide(ConversationRepository conversations, CurrentFix currentFix, Escalation escalation) {
        this.conversations = conversations;
        this.currentFix = currentFix;
        this.escalation = escalation;
    }

    void begin(Conversation c, Fix fix) {
        c.follow(fix);
        show(c, fix, 1);
    }

    void explain(Conversation c) {
        withCurrentStep(
                c,
                (fix, step) -> conversations.add(
                        c.id, Message.explanation(step.explanation() + "\n\n" + step.question(), optionButtons(step))));
    }

    void answer(Conversation c, String label, int optionIndex) {
        withCurrentStep(c, (fix, step) -> {
            c.answered(step.instruction(), label);
            String next = step.options().get(optionIndex).next();
            switch (next) {
                case Option.DONE -> solved(c);
                case Option.FAIL -> escalation.escalate(c);
                default -> show(c, fix, Integer.parseInt(next));
            }
        });
    }

    /** Shows the step before the current one again. */
    void back(Conversation c) {
        withCurrentStep(
                c,
                (fix, step) -> fix.steps().stream()
                        .filter(s -> c.lastAnswerWasTo(s.instruction()))
                        .findFirst()
                        .ifPresentOrElse(
                                previous -> {
                                    c.takeBackLastAnswer();
                                    show(c, fix, previous.no());
                                },
                                () -> conversations.add(
                                        c.id,
                                        Message.bot(
                                                "This is the first step. Please select one of these,"
                                                        + " or type your problem again.",
                                                optionButtons(step)))));
    }

    /** Present if the current step asks whether the problem is solved, with one button for yes and one for no. */
    Optional<ResultQuestion> resultQuestion(Conversation c) {
        return currentFix.of(c).filter(fix -> c.state == State.GUIDING).flatMap(fix -> {
            Step step = fix.step(c.currentStep);
            List<Button> buttons = optionButtons(step);
            List<String> next = step.options().stream().map(Option::next).toList();
            int solved = next.indexOf(Option.DONE);
            if (next.size() != 2 || solved < 0 || next.get(1 - solved).equals(Option.DONE)) return Optional.empty();
            return ResultQuestion.of(buttons.get(solved), buttons.get(1 - solved), fix.problem(), step.question());
        });
    }

    void fixChanged(Conversation c) {
        c.state = State.NEW;
        conversations.add(
                c.id, Message.bot("This fix was changed by the team just now. Please type your problem again."));
    }

    private void withCurrentStep(Conversation c, BiConsumer<Fix, Step> action) {
        currentFix.of(c).ifPresentOrElse(fix -> action.accept(fix, fix.step(c.currentStep)), () -> fixChanged(c));
    }

    private void solved(Conversation c) {
        c.state = State.RESOLVED;
        conversations.add(
                c.id,
                Message.bot(
                        "Very good, the problem is solved. No ticket is needed.\nWas this help useful?",
                        new Button("Yes, useful", "rate:yes"),
                        new Button("Not useful", "rate:no")));
    }

    private void show(Conversation c, Fix fix, int stepNo) {
        Step step = fix.step(stepNo);
        c.showing(stepNo);
        List<Button> buttons = optionButtons(step);
        if (step.explanation() != null) buttons.add(Button.EXPLAIN_MORE);
        int total = c.stepsShown - 1 + longestPath(fix, stepNo);
        conversations.add(
                c.id, Message.step(new StepView(c.stepsShown, total, step.instruction(), step.question()), buttons));
    }

    private static List<Button> optionButtons(Step step) {
        List<Button> buttons = new ArrayList<>();
        for (int i = 0; i < step.options().size(); i++)
            buttons.add(new Button(step.options().get(i).label(), "opt:" + i));
        return buttons;
    }

    /** The largest number of steps that can still follow, counting this one. */
    private static int longestPath(Fix fix, int stepNo) {
        return 1
                + fix.step(stepNo).options().stream()
                        .map(Option::next)
                        .filter(next -> next.matches("\\d+"))
                        .mapToInt(Integer::parseInt)
                        .filter(next -> next > stepNo && next <= fix.steps().size())
                        .map(next -> longestPath(fix, next))
                        .max()
                        .orElse(0);
    }
}
