package com.incidentassistant.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** Types replies into a real chat while the bot asks "Can you see the IRN now?" */
class TypedRepliesTest extends ApiTest {
    private record Example(String expected, String reply, String got) {
        boolean wrong() {
            return !got.equals(expected);
        }
    }

    private Reply atLastStep() {
        return press("dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "Processed");
    }

    private String understoodAs(String text) {
        Reply r = say("dealer", atLastStep(), text);
        return switch (r.body().get("state").asString()) {
            case "RESOLVED" -> "SOLVED";
            case "ESCALATED" -> r.last().get("text").asString().contains("Answer: " + text) ? "NOT_SOLVED" : "SUPPORT";
            case "GUIDING" ->
                r.last().get("kind").asString().equals("STEP")
                                && r.last().get("step").get("no").asInt() == 1
                        ? "BACK"
                        : "ASK";
            default -> "OTHER";
        };
    }

    private List<Example> run(String set) throws IOException {
        List<Example> examples = new ClassPathResource("typed-replies.txt")
                .getContentAsString(StandardCharsets.UTF_8)
                .lines()
                .filter(l -> l.startsWith(set))
                .map(l -> l.split("\\s*\\|\\s*", 3))
                .map(p -> new Example(p[1], p[2], understoodAs(p[2])))
                .toList();
        examples.stream().filter(Example::wrong).forEach(e -> System.out.println("REPLY " + set + " " + e));
        return examples;
    }

    @Test
    void examplesUsedForTheRuleAreUnderstood() throws IOException {
        assertThat(run("TUNE")).noneMatch(Example::wrong);
    }

    /** Closing a chat while the problem is still there is the worst mistake, so it is not allowed at all. */
    @Test
    void newRepliesAreNeverWronglySolvedAndMostlyUnderstood() throws IOException {
        List<Example> examples = run("CHECK");
        assertThat(examples).noneMatch(e -> e.wrong() && e.got().equals("SOLVED"));
        assertThat(examples.stream().filter(Example::wrong)).hasSizeLessThanOrEqualTo(examples.size() / 5);
    }

    /** The words of the problem are expected in a reply, but here they describe the trouble. */
    @Test
    void repeatingTheProblemIsNotSolved() {
        Reply r = press("dealer", ask("dealer", "part stock showing zero"), "No, I changed it");
        assertThat(r.last().get("step").get("question").asString()).isEqualTo("Is the stock correct now?");
        for (String text : List.of("stock is showing zero", "now it is showing zero", "yes showing zero")) {
            r = say("dealer", r, text);
            assertThat(r.body().get("state").asString()).as(text).isEqualTo("GUIDING");
        }
        assertThat(say("dealer", r, "stock is correct now").body().get("state").asString())
                .isEqualTo("RESOLVED");
    }

    @Test
    void yesIsBadNewsWhenTheQuestionAsksForTheTrouble() {
        String where = " where question = 'Can you see the IRN now?'";
        String options = "select options::text from fix_steps" + where;
        String set = "update fix_steps set question = ?, options = ?::jsonb where question = ?";
        String before = jdbc.sql(options).query(String.class).single();
        jdbc.sql(set)
                .params(
                        "Is the IRN still missing?",
                        "[{\"label\":\"Yes, missing\",\"next\":\"FAIL\"},{\"label\":\"No, it is there\","
                                + "\"next\":\"DONE\"}]",
                        "Can you see the IRN now?")
                .update();
        try {
            assertThat(say("dealer", atLastStep(), "yes").body().get("state").asString())
                    .isEqualTo("ESCALATED");
            assertThat(say("dealer", atLastStep(), "no").body().get("state").asString())
                    .isEqualTo("RESOLVED");
        } finally {
            jdbc.sql(set)
                    .params("Can you see the IRN now?", before, "Is the IRN still missing?")
                    .update();
        }
    }

    @Test
    void backShowsThePreviousStepAndForgetsItsAnswer() {
        Reply r = say("dealer", atLastStep(), "go back");
        assertThat(r.last().get("step").get("instruction").asString()).contains("e-invoice status");
        assertThat(r.body().get("solution").get("steps").get(0).get("state").asString())
                .isEqualTo("CURRENT");
        r = press(
                "dealer", press("dealer", press("dealer", r, "Not processed"), "Yes, it is correct"), "No, still same");
        assertThat(r.last().get("text").asString())
                .contains("Answer: Not processed")
                .doesNotContain("Answer: Processed");
    }

    @Test
    void backOnTheFirstStepKeepsTheStep() {
        Reply r = say("dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "back");
        assertThat(r.last().get("text").asString()).contains("first step");
        assertThat(press("dealer", r, "Processed").last().get("step").get("no").asInt())
                .isEqualTo(2);
    }

    @Test
    void supportIsPossibleBeforeTheFirstStep() {
        Reply r = say("dealer", ask("dealer", "irn not generated"), "i want talk support person");
        assertThat(r.last().get("kind").asString()).isEqualTo("DRAFT");
        assertThat(r.last().get("text").asString()).contains("Problem: irn not generated");
    }

    @Test
    void supportWithoutAProblemAsksForTheProblem() {
        Reply r = ask("dealer", "i want talk support person");
        assertThat(r.body().get("state").asString()).isEqualTo("NEW");
        assertThat(r.last().get("text").asString()).contains("type your problem first");
        assertThat(say("dealer", r, "irn not generated").last().get("text").asString())
                .isEqualTo("Which screen are you on?");
    }

    @Test
    void anotherProblemWithAFixReplacesTheRunningOne() {
        Reply r = say("dealer", atLastStep(), "receipt not printing");
        assertThat(r.body().get("solution").get("problem").asString()).isEqualTo("Receipt not printing");
    }

    @Test
    void notWorkingIsNoAnswerToAQuestionAboutSomethingElse() {
        Reply r = say(
                "dealer", press("dealer", ask("dealer", "irn not generated"), "Create invoice"), "still not working");
        assertThat(r.body().get("state").asString()).isEqualTo("GUIDING");
        assertThat(r.last().get("text").asString()).contains("select one of these");
    }
}
