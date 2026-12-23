package com.incidentassistant.matching;

import com.incidentassistant.fix.Fix;
import com.incidentassistant.fix.FixRepository;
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
    private static final double UNKNOWN = 0.12;
    /** nomic-embed-text ke liye naapi hui seema. Model badle to dobara naapna. */
    private static final double SAME_MEANING = 0.49;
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

        List<Candidate> byMeaning = meanings.rank(question, internal).stream().filter(c -> c.score() >= SAME_MEANING).toList();
        if (best(byWords) < UNKNOWN && byMeaning.isEmpty()) return new MatchResult.Unknown();
        return new MatchResult.Choices(closest(byMeaning, byWords));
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

    private static double best(List<Candidate> ranked) {
        return ranked.isEmpty() ? 0 : ranked.getFirst().score();
    }

    /** Matlab ka pehla, shabdon ka pehla, phir baaki. AI sirf options deta hai, faisla user ka. */
    private static List<String> closest(List<Candidate> byMeaning, List<Candidate> byWords) {
        Set<String> names = new LinkedHashSet<>();
        if (byMeaning.isEmpty()) {
            byWords.forEach(c -> names.add(c.problem()));
        } else {
            names.add(byMeaning.getFirst().problem());
            if (best(byWords) >= UNKNOWN) names.add(byWords.getFirst().problem());
            byMeaning.forEach(c -> names.add(c.problem()));
        }
        return names.stream().limit(MAX_CHOICES).toList();
    }
}
