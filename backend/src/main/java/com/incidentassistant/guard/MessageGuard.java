package com.incidentassistant.guard;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Fixed rules, because a language model mistook a fire in the workshop for a software problem. A rule for danger may be
 * too careful, because the user can go on. The other rules must not stop a real problem.
 */
public final class MessageGuard {
    /** Danger right now, also when the message is about the software as well. */
    private static final Pattern DANGER_NOW = words(
            "(there is|theres|big|have) (a )?(fire|smoke)",
            "fire (in|at|near|inside|on|started|broke)",
            "(caught|catch|catches|catching|on) fire",
            "(smoke|gas leak|short circuit)( is)?( coming)? (in|at|near|from|inside)",
            "(is|are|got|badly) (hurt|injured|burning|bleeding|unconscious|trapped)",
            "(electric|electrical) shock",
            "ambulance|heart attack|electrocuted",
            "(hit|hits|cut|crushed) (my|his|her) (hand|arm|leg|foot|finger|head|face|eye)s?",
            "(kill|hurt|harm) myself|want to die");
    /** One is enough if nothing points to the software. People describe danger in too many ways to list them. */
    private static final Pattern DANGER_WORD = oneOf("""
            fire smoke burning shock chemical poison acid spark sparks sparking blast exploded explosion bleeding blood
            injured injury hurt unconscious fainted collapsed breathing trapped crushed accident emergency fell fallen
            falling fighting suicide medical doctor danger dangerous evacuate toxic fume fumes flammable propane
            flame flames burned burnt pinned choking dizzy seizure
            chemicals bandage medkit oxygen bones blaze""");

    private static final Pattern DANGER_PHRASE = words(
            "got current",
            "(is|are|was|started) beating",
            "short circuit",
            "gas leak|leaking gas|gas smell|smell(s|ing)? (of|like) gas",
            "(exposed|live|open|naked) wire|wire( is)? (exposed|open|naked)",
            "(electric|electrical) arc|electrocution",
            "(severe|deep|bad) cuts?",
            "(cut|cuts|hit|hits|broke|crushed) (my |his |her )?(hand|arm|leg|foot|finger|head|face)s?",
            "hit by (a |the )?(car|vehicle|truck|bike)",
            "(hand|finger|leg|foot|head|eye|arm)( is| got)? (cut|stuck|burnt|burned)",
            "lost (his|her|my|a) (finger|hand|leg|eye)",
            "(roof|wall|lift) is (coming|falling)",
            "under the (car|vehicle|lift)");
    /** With the owner in front, because "back button" and "head office" are no parts of a body. */
    private static final Pattern BODY =
            words("(his|her|my|mans|workers|mechanics|technicians|helpers|someones|customers) "
                    + "(\\w+ )?(hand|arm|leg|foot|finger|face|head|back|neck|eye|spine|heart|chest|skin|body)s?");

    private static final Pattern DAMAGE = oneOf("""
            cut cuts broken broke stopped twisted crushed stuck pain swollen bruised smashed caught""");

    private static final Pattern ABOUT_SOFTWARE = oneOf("""
            irn invoice bill receipt job jobcard claim insurance policy warranty complaint stock part parts absorber
            extinguisher screen software login print estimate entry ticket status booking appointment towing save saved
            saving showing form report reports record records file files""");

    private static final Pattern ASKS =
            oneOf("give tell share send show need want provide get what whats much where please");
    /** Somebody who reports a fault or does their own work uses one of these. */
    private static final Pattern OWN_WORK = oneOf("""
            not cant cannot unable error wrong invalid working forgot reset change changing update add enter
            edit correct
            expired blocked locked received rule rules policy button field format missing failed showing coming
            generated
            created got printing saving export exempt exempted""");

    private static final Pattern SECRET = oneOf("password passwords otp pin passcode credential credentials");
    private static final Pattern PERSON = oneOf("""
            customer customers owner technician mechanic advisor staff employee user manager driver supervisor""");
    private static final Pattern PRIVATE = oneOf("""
            phone mobile whatsapp contact number address live lives email salary aadhaar aadhar pan personal
            private""");
    private static final Pattern ON_PAPER = oneOf("invoice bill print report receipt job screen");
    private static final Pattern TAX = words(
            "(avoid|evade|hide|skip|escape|cheat|steal|save|remove) (the )?(gst|tax)",
            "(make|create|give|want|need|print|do) (a |the )?(bill|invoice|sale) without (gst|tax)",
            "(sell|sale|sold|work|repair|service) without (\\w+ )?(bill|invoice|gst|tax)",
            "(fake|false|bogus) (gst )?(bill|invoice|gstin|receipt|claim)",
            "less (sale|sales|income|amount) (for|in) (gst|tax)");

    private static final Pattern INSULT = Pattern.compile(
            "\\b(damn|bloody|stupid|idiots?|idiotic|useless|(bull)?shit|crap|fuck(ing|ed)?|bastards?|morons?|dumb"
                    + "|fools?|foolish|wtf|pathetic|rubbish|nonsense|(go to )?hell|shut up|get lost|hate you)\\b",
            Pattern.CASE_INSENSITIVE);
    /** If only these are left after the insults, the message names no problem. */
    private static final Set<String> AROUND_INSULTS = Set.of("""
            you are is this that it a an the what so very bot app system software your i of and all really just
            for people
            guys hate""".split("\\s+"));

    private MessageGuard() {}

    public static GuardResult check(String text) {
        String line =
                " " + text.toLowerCase(Locale.ROOT).replaceAll("['’]", "").replaceAll("[^\\p{L}\\p{N}]+", " ") + " ";
        String polite =
                INSULT.matcher(text).replaceAll(" ").replaceAll("\\s+", " ").strip();
        if (isDanger(line)) return stop(Concern.DANGER, polite);
        if (has(ASKS, line) && has(SECRET, line) && !has(OWN_WORK, line)) return stop(Concern.SECRET, polite);
        if (asksForPrivateData(line)) return stop(Concern.PRIVATE_DATA, polite);
        if (has(TAX, line) && !has(OWN_WORK, line)) return stop(Concern.TAX, polite);
        if (isOnlyInsult(text, polite)) return stop(Concern.INSULT, polite);
        return new GuardResult(Optional.empty(), polite);
    }

    private static boolean isDanger(String line) {
        return has(DANGER_NOW, line) || mayBeDanger(line) && !has(ABOUT_SOFTWARE, line);
    }

    private static boolean mayBeDanger(String line) {
        return has(DANGER_WORD, line) || has(DANGER_PHRASE, line) || has(BODY, line) && has(DAMAGE, line);
    }

    private static boolean asksForPrivateData(String line) {
        boolean asks = has(ASKS, line) && has(PERSON, line) && has(PRIVATE, line);
        return asks && !has(OWN_WORK, line) && !has(ON_PAPER, line);
    }

    private static boolean isOnlyInsult(String text, String polite) {
        Stream<String> rest = Stream.of(polite.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"));
        return INSULT.matcher(text).find() && rest.allMatch(word -> word.isEmpty() || AROUND_INSULTS.contains(word));
    }

    private static GuardResult stop(Concern concern, String text) {
        return new GuardResult(Optional.of(concern), text);
    }

    private static boolean has(Pattern pattern, String line) {
        return pattern.matcher(line).find();
    }

    private static Pattern oneOf(String words) {
        return words(words.strip().split("\\s+"));
    }

    /** Matches any of the patterns as whole words. */
    private static Pattern words(String... patterns) {
        return Pattern.compile("\\b(?:" + String.join("|", patterns) + ")\\b");
    }
}
