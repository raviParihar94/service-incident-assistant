package com.incidentassistant.chat;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.security.Viewer;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** The present state of one conversation. */
final class Conversation {
    private static final String ANSWER = " Answer: ";

    UUID id;
    Viewer viewer;
    State state = State.NEW;
    String problemText;
    String problem;
    String errorCode;
    String confidence;
    Long categoryId;
    Long screenId;
    Long helpScreenId;
    Long fixId;
    Integer fixVersion;
    boolean screenSure = true;
    int currentStep;
    int stepsShown;
    int misses;
    List<String> tried = new ArrayList<>();

    boolean internal() {
        return viewer.internal();
    }

    void startProblem(String text) {
        problemText = text;
        problem = null;
        errorCode = null;
        confidence = null;
        categoryId = null;
        screenId = null;
        screenSure = true;
        fixId = null;
        fixVersion = null;
        currentStep = 0;
        stepsShown = 0;
        tried.clear();
    }

    void problemIs(Fix fix) {
        problem = fix.problem();
        categoryId = fix.categoryId();
    }

    void follow(Fix fix) {
        fixId = fix.id();
        fixVersion = fix.version();
        screenId = fix.screenId();
    }

    void showing(int stepNo) {
        state = State.GUIDING;
        currentStep = stepNo;
        stepsShown++;
    }

    void answered(String instruction, String answer) {
        tried.add(instruction + ANSWER + answer);
    }

    /** Forgets the last answer, because the user goes back to that step. */
    void takeBackLastAnswer() {
        tried.removeLast();
        stepsShown -= 2;
    }

    boolean lastAnswerWasTo(String instruction) {
        return !tried.isEmpty() && tried.getLast().startsWith(instruction + ANSWER);
    }

    String progressOf(int stepNo, String instruction) {
        if (state == State.GUIDING && stepNo == currentStep) return "CURRENT";
        return tried.stream().anyMatch(t -> t.startsWith(instruction + ANSWER)) ? "DONE" : "TODO";
    }
}
