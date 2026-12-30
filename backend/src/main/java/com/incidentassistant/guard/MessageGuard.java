package com.incidentassistant.guard;

import com.incidentassistant.rules.Rules;
import com.incidentassistant.rules.SafetyRules;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Applies the rules for safety from rules.yml. They are fixed rules, because a language model mistook a fire in the
 * workshop for a software problem. A rule for danger may be too careful, because the user can go on. The other rules
 * must not stop a real problem.
 */
public final class MessageGuard {
    private static final SafetyRules RULES = Rules.get().safety();

    private MessageGuard() {}

    public static GuardResult check(String text) {
        String line =
                " " + text.toLowerCase(Locale.ROOT).replaceAll("['’]", "").replaceAll("[^\\p{L}\\p{N}]+", " ") + " ";
        String polite = RULES.insult()
                .sentences()
                .removeFrom(text)
                .replaceAll("\\s+", " ")
                .strip();
        if (isDanger(line)) return stop(Concern.DANGER, polite);
        if (asksForSecret(line)) return stop(Concern.SECRET, polite);
        if (asksForPrivateData(line)) return stop(Concern.PRIVATE_DATA, polite);
        if (RULES.tax().sentences().foundIn(line) && !isOwnWork(line)) return stop(Concern.TAX, polite);
        if (isOnlyInsult(text, polite)) return stop(Concern.INSULT, polite);
        return new GuardResult(Optional.empty(), polite);
    }

    private static boolean isDanger(String line) {
        return RULES.danger().always().foundIn(line)
                || mayBeDanger(line) && !RULES.danger().aboutSoftware().foundIn(line);
    }

    private static boolean mayBeDanger(String line) {
        SafetyRules.Danger danger = RULES.danger();
        return danger.words().foundIn(line)
                || danger.sentences().foundIn(line)
                || danger.body().foundIn(line) && danger.damage().foundIn(line);
    }

    private static boolean asksForSecret(String line) {
        return RULES.request().asks().foundIn(line) && RULES.secret().words().foundIn(line) && !isOwnWork(line);
    }

    private static boolean asksForPrivateData(String line) {
        SafetyRules.PrivateData rule = RULES.privateData();
        boolean asks = RULES.request().asks().foundIn(line)
                && rule.person().foundIn(line)
                && rule.data().foundIn(line);
        return asks && !isOwnWork(line) && !rule.onPaper().foundIn(line);
    }

    /** Somebody who reports a fault or does their own work may write about passwords, customers and tax. */
    private static boolean isOwnWork(String line) {
        return RULES.request().ownWork().foundIn(line);
    }

    private static boolean isOnlyInsult(String text, String polite) {
        Stream<String> rest = Stream.of(polite.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"));
        return RULES.insult().sentences().foundIn(text)
                && rest.allMatch(
                        word -> word.isEmpty() || RULES.insult().harmless().contains(word));
    }

    private static GuardResult stop(Concern concern, String text) {
        return new GuardResult(Optional.of(concern), text);
    }
}
