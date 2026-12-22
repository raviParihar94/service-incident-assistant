package com.incidentassistant;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** API aur database ke beech chalne wale chhote records. */
final class Model {
    private Model() {}

    enum State { NEW, CHOOSING, COLLECTING, GUIDING, RESOLVED, ESCALATED }
    enum Audience { ALL, INTERNAL }

    record Button(String label, String action) {}
    record StepView(int no, int total, String instruction, String question) {}
    record PastItem(String solution, List<String> ticketNos) {}
    record Past(int total, int notRecorded, List<PastItem> items) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Message(String role, String kind, String text, List<Button> buttons, StepView step, Past past) {
        static Message user(String text) { return new Message("USER", "TEXT", text, List.of(), null, null); }
        static Message bot(String text, List<Button> buttons) { return new Message("BOT", "TEXT", text, buttons, null, null); }
        static Message explain(String text, List<Button> buttons) { return new Message("BOT", "EXPLAIN", text, buttons, null, null); }
        static Message ai(String text, List<Button> buttons) { return new Message("BOT", "AI", text, buttons, null, null); }
        static Message draft(String text) { return new Message("BOT", "DRAFT", text, List.of(), null, null); }
    }

    record Match(String ticketNo, String title, String type, String status, String date, int similarity, String solution) {}
    /** state: DONE, CURRENT ya TODO */
    record SolutionStep(int no, String instruction, String state) {}
    record Solution(String problem, String type, String match, int similarCount, String likelyCause, String checklist, List<SolutionStep> steps) {}
    record ChatView(UUID id, State state, List<Message> messages, List<Match> matches, Solution solution) {}
    record TopIncident(String title, String type, int count, String lastSeen, String solution, boolean hasFix) {}
    record Stats(int incidents, int types, String from, String to) {}
    record StartRequest(@Size(max = 40) String screen) {}
    record SendRequest(@Size(max = 500) String text, @Size(max = 200) String action) {}
    record Recent(UUID id, String text) {}

    record Candidate(String problem, double score) {}
    /** next: agle step ka number, DONE ya FAIL */
    record Option(String label, String next) {}
    record Step(int no, String instruction, String question, String explanation, List<Option> options) {}
    record Fix(long id, String problem, List<String> phrases, long categoryId, String type, long screenId, String screen, String likelyCause, String checklist,
               String errorCode, String status, Audience audience, String createdBy, String approvedBy, int version, List<Step> steps) {}

    record StepRequest(@NotBlank @Size(max = 300) String instruction, @Size(max = 400) String explanation) {}
    record FixRequest(@NotBlank @Size(max = 120) String problem, @Size(max = 20) List<@NotBlank @Size(max = 120) String> phrases,
                      @NotBlank @Size(max = 60) String type, @NotBlank @Size(max = 60) String screen, @Size(max = 40) String errorCode,
                      @Size(max = 300) String likelyCause, @Size(max = 160) String checklist, @NotNull Audience audience, @NotEmpty @Size(max = 15) List<@Valid @NotNull StepRequest> steps) {}
}
