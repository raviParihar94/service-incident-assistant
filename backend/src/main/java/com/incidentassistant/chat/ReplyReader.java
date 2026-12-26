package com.incidentassistant.chat;

import com.incidentassistant.matching.WordSearch;
import com.incidentassistant.text.TextNormalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/** Finds which button a typed reply means. */
@Component
class ReplyReader {
    private static final double SAME_LABEL = 0.45;
    private static final Pattern WANTS_EXPLANATION = Pattern.compile("\\b(explain|how|where|understand|why|what)\\b");
    private static final Pattern UNSURE = Pattern.compile("\\b(not sure|don'?t know|dont|no idea)\\b");

    private final WordSearch words;
    private final TextNormalizer normalizer;

    ReplyReader(WordSearch words, TextNormalizer normalizer) {
        this.words = words;
        this.normalizer = normalizer;
    }

    /** The answer to "Did it work?". A reply that is not clear gives no button, so the bot asks again. */
    Optional<Button> read(ResultQuestion question, String text, List<Button> buttons) {
        String reply = normalizer.normalize(text);
        Optional<Button> pressed = sameLabel(reply, buttons);
        if (pressed.isPresent()) return pressed;
        return switch (ReplyMeaning.of(text, question.goodNews())) {
            case SOLVED -> Optional.of(question.solved());
            case NOT_SOLVED -> Optional.of(question.notSolved());
            default ->
                Optional.of(Button.EXPLAIN_MORE)
                        .filter(b -> buttons.contains(b)
                                && WANTS_EXPLANATION.matcher(reply).find());
        };
    }

    Optional<Button> read(State state, String text, List<Button> buttons) {
        if (buttons.isEmpty()) return Optional.empty();
        String reply = normalizer.normalize(text);
        if (state == State.GUIDING && WANTS_EXPLANATION.matcher(reply).find() && buttons.contains(Button.EXPLAIN_MORE))
            return Optional.of(Button.EXPLAIN_MORE);
        if (state == State.COLLECTING && UNSURE.matcher(reply).find()) return Optional.of(buttons.getLast());
        return sameLabel(reply, buttons).or(() -> yesOrNo(reply, buttons)).or(() -> closestLabel(reply, buttons));
    }

    private Optional<Button> sameLabel(String reply, List<Button> buttons) {
        return buttons.stream().filter(b -> label(b).equals(reply)).findFirst();
    }

    private Optional<Button> yesOrNo(String reply, List<Button> buttons) {
        String first = firstWord(reply);
        if (!first.equals("yes") && !first.equals("no")) return Optional.empty();
        return buttons.stream().filter(b -> firstWord(label(b)).equals(first)).findFirst();
    }

    private Optional<Button> closestLabel(String reply, List<Button> buttons) {
        record Scored(Button button, double score) {}
        return buttons.stream()
                .map(b -> new Scored(b, words.similarity(reply, label(b))))
                .max(Comparator.comparingDouble(Scored::score))
                .filter(s -> s.score() >= SAME_LABEL)
                .map(Scored::button);
    }

    private String label(Button button) {
        return normalizer.normalize(button.label());
    }

    private static String firstWord(String text) {
        return text.split("\\W", 2)[0];
    }
}
