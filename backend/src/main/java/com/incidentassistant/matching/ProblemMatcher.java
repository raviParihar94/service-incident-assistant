package com.incidentassistant.matching;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.matching.Meanings.TypeCandidate;
import com.incidentassistant.text.TextNormalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/** Decides from the user's words which problem it is and how sure that is. */
@Component
public class ProblemMatcher {
    // These limits were chosen on made-up data. Check the Accuracy page and adjust them with real data.
    private static final double CLEAR = 0.4;
    private static final double CLEAR_GAP = 0.08;
    /** Without AI, this much word similarity is enough to offer options. */
    private static final double SOME_WORDS = 0.12;
    /** With AI on and no match by meaning, words must be at least this similar. */
    private static final double MANY_WORDS = 0.25;
    // The limits below are for nomic-embed-text. Measure again after changing the model.
    private static final double SAME_MEANING = 0.55;
    private static final double SAME_TYPE = 0.7;
    private static final double TYPE_GAP = 0.06;
    /**
     * From here on a type without a fix is offered. Most off-topic questions on the TUNE list are near or below
     * this.
     */
    private static final double KNOWN_TYPE = 0.58;
    /**
     * An option this much further away in meaning than the best one is noise. The right one was never lost on the
     * TUNE questions.
     */
    private static final double OPTION_GAP = 0.08;
    /**
     * A problem with a fix helps the user more than a type without one, so the best one may be a little further
     * away.
     */
    private static final double FIX_GAP = 0.1;

    private static final int MAX_CHOICES = 3;

    private final FixRepository fixes;
    private final WordSearch words;
    private final MeaningSearch meanings;
    private final TextNormalizer normalizer;

    ProblemMatcher(FixRepository fixes, WordSearch words, MeaningSearch meanings, TextNormalizer normalizer) {
        this.fixes = fixes;
        this.words = words;
        this.meanings = meanings;
        this.normalizer = normalizer;
    }

    public MatchResult match(String text, boolean internal) {
        Optional<Fix> coded = fixes.approvedByErrorCode(text, internal);
        if (coded.isPresent()) return new MatchResult.ErrorCode(coded.get());

        String question = normalizer.normalize(text);
        List<Candidate> byWords = words.rank(question, internal);
        if (isClear(byWords) && sameSubject(question, byWords.getFirst().problem(), internal))
            return new MatchResult.Clear(byWords.getFirst().problem());

        Optional<Meanings> meaning = meanings.find(question, internal);
        Optional<TypeCandidate> noFix = meaning.flatMap(ProblemMatcher::typeWithoutFix);
        if (noFix.isPresent())
            return new MatchResult.NoFix(noFix.get().categoryId(), noFix.get().type());

        boolean wordsHelp = best(byWords) >= (meaning.isPresent() ? MANY_WORDS : SOME_WORDS);
        List<Choice> options = meaning.map(
                        m -> options(m, wordsHelp ? byWords.getFirst().problem() : null))
                .orElseGet(() -> wordsHelp
                        ? byWords.stream()
                                .limit(MAX_CHOICES)
                                .map(c -> Choice.problem(c.problem()))
                                .toList()
                        : List.of());
        return options.isEmpty() ? new MatchResult.Unknown() : new MatchResult.Choices(options);
    }

    /**
     * Tells whether the user typed a new problem in the middle of a conversation. running: the problem that does
     * not count as new, or null.
     */
    public boolean looksLikeNewProblem(String text, String running, boolean internal, double atLeast) {
        List<Candidate> ranked = words.rank(normalizer.normalize(text), internal);
        return best(ranked) >= atLeast && !ranked.getFirst().problem().equals(running)
                || fixes.approvedByErrorCode(text, internal).isPresent();
    }

    /** Similar spelling alone would start the IRN fix for "gate pass not generated". */
    private boolean sameSubject(String question, String problem, boolean internal) {
        List<Fix> found = fixes.approvedFor(problem, internal);
        List<String> phrases = Stream.concat(Stream.of(problem), found.stream().flatMap(f -> f.phrases().stream()))
                .map(normalizer::normalize)
                .distinct()
                .toList();
        return QuestionSubject.fits(
                question,
                phrases,
                found.stream().map(f -> normalizer.normalize(f.screen())).toList());
    }

    private static boolean isClear(List<Candidate> ranked) {
        double second = ranked.size() < 2 ? 0 : ranked.get(1).score();
        return best(ranked) >= CLEAR && best(ranked) - second >= CLEAR_GAP;
    }

    /**
     * A ticket of this type can be written without asking: past tickets match well and no other type or problem is
     * nearly as close.
     */
    static Optional<TypeCandidate> typeWithoutFix(Meanings meaning) {
        List<TypeCandidate> types = meaning.noFixTypes();
        double next = Math.max(
                best(meaning.problems()), types.size() < 2 ? 0 : types.get(1).score());
        return types.stream().findFirst().filter(t -> t.score() >= SAME_TYPE && t.score() - next >= TYPE_GAP);
    }

    private static double best(List<Candidate> ranked) {
        return ranked.isEmpty() ? 0 : ranked.getFirst().score();
    }

    /**
     * The closest by meaning, then the best by words, then the rest. Unrelated options make a user doubt the right
     * one, so only
     * those close to the best meaning stay. byWords: may be null.
     */
    static List<Choice> options(Meanings meaning, String byWords) {
        record Scored(Choice choice, double score) {}
        List<Scored> all = Stream.concat(
                        meaning.problems().stream().map(c -> new Scored(Choice.problem(c.problem()), c.score())),
                        meaning.noFixTypes().stream()
                                .map(t -> new Scored(Choice.type(t.categoryId(), t.type()), t.score())))
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .toList();
        double enough = all.isEmpty() ? 0 : all.getFirst().score() - OPTION_GAP;
        List<Choice> close = all.stream()
                .filter(o -> o.score() >= enough && o.score() >= (o.choice().hasFix() ? SAME_MEANING : KNOWN_TYPE))
                .map(Scored::choice)
                .toList();
        Optional<Choice> words = Optional.ofNullable(byWords).map(Choice::problem);
        if (close.isEmpty()) return words.stream().toList();
        Stream<Choice> wordsIfClose =
                words.filter(w -> all.stream().anyMatch(o -> o.choice().equals(w) && o.score() >= enough)).stream();
        List<Choice> ordered = Stream.of(close.stream().limit(1), wordsIfClose, close.stream())
                .flatMap(x -> x)
                .distinct()
                .toList();
        Optional<Choice> bestFix = all.stream()
                .filter(o -> o.choice().hasFix())
                .findFirst()
                .filter(o ->
                        o.score() >= SAME_MEANING && o.score() >= all.getFirst().score() - FIX_GAP)
                .map(Scored::choice);
        return withBestFix(ordered, bestFix);
    }

    /** Gives the last place to the best problem with a fix if no other option has one. */
    private static List<Choice> withBestFix(List<Choice> ordered, Optional<Choice> bestFix) {
        List<Choice> first = ordered.stream().limit(MAX_CHOICES).toList();
        if (bestFix.isEmpty() || first.stream().anyMatch(Choice::hasFix)) return first;
        return Stream.concat(first.stream().limit(MAX_CHOICES - 1), bestFix.stream())
                .toList();
    }
}
