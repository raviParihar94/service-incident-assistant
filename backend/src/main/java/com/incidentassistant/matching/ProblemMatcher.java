package com.incidentassistant.matching;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.matching.Meanings.TypeCandidate;
import com.incidentassistant.text.TextNormalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Chatbot ka dimaag: user ke shabdon se pehchanta hai ki problem kaunsi hai aur kitna bharosa hai. */
@Component
public class ProblemMatcher {
    // Seemayein nakli data par rakhi hain; asli data aane par Accuracy screen dekhkar badalni hain.
    private static final double CLEAR = 0.4;
    private static final double CLEAR_GAP = 0.08;
    /** AI band ho to shabdon ka itna milna options dikhane ke liye kaafi hai. */
    private static final double SOME_WORDS = 0.12;
    /** AI chalu ho aur use matlab na mile, to shabd isse zyada milne chahiye. */
    private static final double MANY_WORDS = 0.25;
    // Neeche ki teen seemayein nomic-embed-text ke liye hain. Model badle to dobara naapna.
    private static final double SAME_MEANING = 0.55;
    private static final double SAME_TYPE = 0.7;
    private static final double TYPE_GAP = 0.08;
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
        if (isClear(byWords)) return new MatchResult.Clear(byWords.getFirst().problem());

        Optional<Meanings> meaning = meanings.find(question, internal);
        Optional<TypeCandidate> noFix = meaning.flatMap(ProblemMatcher::typeWithoutFix);
        if (noFix.isPresent()) return new MatchResult.NoFix(noFix.get().categoryId(), noFix.get().type());

        List<Candidate> byMeaning = meaning.map(Meanings::problems).orElse(List.of()).stream()
            .filter(c -> c.score() >= SAME_MEANING).toList();
        boolean wordsHelp = best(byWords) >= (meaning.isPresent() ? MANY_WORDS : SOME_WORDS);
        if (!wordsHelp && byMeaning.isEmpty()) return new MatchResult.Unknown();
        return new MatchResult.Choices(closest(byMeaning, byWords, wordsHelp));
    }

    /** Chalti baatcheet ke beech user ne nayi problem likhi hai ya nahi, ye jaanne ke liye. */
    public boolean looksLikeProblem(String text, boolean internal, double atLeast) {
        return best(words.rank(normalizer.normalize(text), internal)) >= atLeast
            || fixes.approvedByErrorCode(text, internal).isPresent();
    }

    private static boolean isClear(List<Candidate> ranked) {
        double second = ranked.size() < 2 ? 0 : ranked.get(1).score();
        return best(ranked) >= CLEAR && best(ranked) - second >= CLEAR_GAP;
    }

    /** Purane ticket bahut milte hain, par us type ka fix nahi hai aur koi fix wali problem utni kareeb nahi. */
    private static Optional<TypeCandidate> typeWithoutFix(Meanings meaning) {
        return meaning.noFixTypes().stream().findFirst()
            .filter(t -> t.score() >= SAME_TYPE && t.score() - best(meaning.problems()) >= TYPE_GAP);
    }

    private static double best(List<Candidate> ranked) {
        return ranked.isEmpty() ? 0 : ranked.getFirst().score();
    }

    /** Matlab ka pehla, shabdon ka pehla, phir baaki. AI sirf options deta hai, faisla user ka. */
    private static List<String> closest(List<Candidate> byMeaning, List<Candidate> byWords, boolean wordsHelp) {
        Set<String> names = new LinkedHashSet<>();
        if (byMeaning.isEmpty()) {
            byWords.forEach(c -> names.add(c.problem()));
        } else {
            names.add(byMeaning.getFirst().problem());
            if (wordsHelp) names.add(byWords.getFirst().problem());
            byMeaning.forEach(c -> names.add(c.problem()));
        }
        return names.stream().limit(MAX_CHOICES).toList();
    }
}
