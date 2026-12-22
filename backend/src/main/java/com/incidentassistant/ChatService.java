package com.incidentassistant;

import com.incidentassistant.ConversationRepository.Conversation;
import com.incidentassistant.Model.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

/** Baatcheet ke niyam: kab poochhna hai, kaunsa step dena hai, kab ticket likhna hai. */
@Service
class ChatService {
    // Seemayein nakli data par rakhi hain; asli data aane par test karke badalni hain.
    private static final double CLEAR = 0.4, GAP = 0.08, UNKNOWN = 0.12, LABEL = 0.45, NEW_PROBLEM = 0.6;
    /** nomic-embed-text ke liye 22 namoona sawaalon par naapi hui seema. Model badle to dobara naapna. */
    private static final double SAME_MEANING = 0.49;
    private static final Pattern EXPLAIN = Pattern.compile("\\b(explain|how|where|understand|why|what)\\b");
    private static final Pattern UNSURE = Pattern.compile("\\b(not sure|don'?t know|dont|no idea)\\b");
    private static final Button MORE = new Button("Explain more", "more");

    private final ConversationRepository conversations;
    private final KnowledgeRepository knowledge;

    private final LocalAi ai;
    private final TransactionTemplate tx;

    ChatService(ConversationRepository conversations, KnowledgeRepository knowledge, LocalAi ai, PlatformTransactionManager manager) {
        this.conversations = conversations; this.knowledge = knowledge; this.ai = ai; this.tx = new TransactionTemplate(manager);
    }

    /** Pehla sawaal dheema na ho, isliye vaakyon ke numbers start par hi bana lete hain. */
    @EventListener(ApplicationReadyEvent.class)
    void warmUp() { if (ai.enabled()) Thread.startVirtualThread(knowledge::fillPhraseVectors); }

    /**
     * Approved explanation dikhne ke baad usi ko aur aasan shabdon mein. AI ko kuch second lag sakte hain,
     * isliye us dauraan database lock nahi rakhte; user aage badh gaya ho to jawab phenk dete hain.
     */
    Optional<ChatView> simpleWords(String user, boolean internal, UUID id) {
        Conversation c = conversations.find(id, user, false).orElseThrow(ChatService::missing);
        List<Message> before = conversations.messages(id);
        Optional<Fix> fix = before.getLast().kind().equals("EXPLAIN") ? current(c, internal) : Optional.empty();
        if (fix.isEmpty()) return Optional.empty();
        Step step = fix.get().steps().get(c.currentStep - 1);
        String asked = before.reversed().stream().filter(m -> m.role().equals("USER")).findFirst().map(Message::text).filter(t -> !t.equals(MORE.label())).orElse(null);
        return ai.simpleWords(step.instruction(), step.explanation(), asked).filter(text -> Boolean.TRUE.equals(tx.execute(s -> {
            conversations.find(id, user, true).orElseThrow(ChatService::missing);
            if (conversations.messages(id).size() != before.size()) return false;
            conversations.add(id, Message.ai(text, before.getLast().buttons()), ai.chatModel());
            return true;
        }))).map(text -> view(user, internal, id));
    }

    /** Chalti baatcheet ke beech fix badla ya hataya gaya ho to purane step par nahi chalna. */
    private Optional<Fix> current(Conversation c, boolean internal) {
        return c.fixId == null ? Optional.empty() : knowledge.fix(c.fixId)
            .filter(f -> f.status().equals("APPROVED") && Objects.equals(f.version(), c.fixVersion) && (internal || f.audience() == Audience.ALL));
    }

    @Transactional
    ChatView start(String user, boolean internal, String screenCode) {
        Long screen = screenCode == null || screenCode.isBlank() ? null : knowledge.screenId(screenCode).orElse(null);
        UUID id = conversations.create(user, screen);
        conversations.add(id, Message.bot("Hello. Please tell me your problem in simple words. If you see an error, type it also.", List.of()));
        return view(user, internal, id);
    }

    @Transactional(readOnly = true)
    ChatView view(String user, boolean internal, UUID id) {
        Conversation c = conversations.find(id, user, false).orElseThrow(ChatService::missing);
        List<Match> matches = c.problemText == null ? List.of() : knowledge.similar(knowledge.normalize(c.problemText), c.categoryId);
        return new ChatView(id, c.state, conversations.messages(id), matches, solution(c, internal));
    }

    /** Screen ke neeche wala hissa: type, kaaran aur saare steps, aur user abhi kahan hai. */
    private Solution solution(Conversation c, boolean internal) {
        if (c.problem == null || c.categoryId == null) return null;
        Optional<Fix> fix = current(c, internal);
        List<SolutionStep> steps = fix.map(Fix::steps).orElse(List.of()).stream().map(s -> new SolutionStep(s.no(), s.instruction(),
            c.state == State.GUIDING && s.no() == c.currentStep ? "CURRENT"
                : c.tried.stream().anyMatch(t -> t.startsWith(s.instruction() + " Answer: ")) ? "DONE" : "TODO")).toList();
        return new Solution(c.problem, knowledge.typeName(c.categoryId), c.confidence, knowledge.past(c.categoryId).total(),
            fix.map(Fix::likelyCause).orElse(null), fix.map(Fix::checklist).orElse(null), steps);
    }

    @Transactional
    ChatView send(String user, boolean internal, UUID id, SendRequest r) {
        Conversation c = conversations.find(id, user, true).orElseThrow(ChatService::missing);
        List<Button> buttons = conversations.messages(id).getLast().buttons();
        var turn = new Turn(c, internal);
        if (r.action() != null) {
            Button b = buttons.stream().filter(x -> x.action().equals(r.action())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "This button is no longer active."));
            turn.press(b.label(), b.action());
        } else {
            String text = TextCleaner.mask(r.text());
            if (text == null || text.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type a message.");
            turn.typed(text, buttons);
        }
        conversations.save(c);
        return view(user, internal, id);
    }

    private static ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }

    /** User ke ek message ka poora jawab. */
    private final class Turn {
        final Conversation c;
        final boolean internal;

        Turn(Conversation c, boolean internal) { this.c = c; this.internal = internal; }

        void say(Message m) { conversations.add(c.id, m); }
        void bot(String text, Button... buttons) { say(Message.bot(text, List.of(buttons))); }

        void typed(String text, List<Button> buttons) {
            if (!buttons.isEmpty()) {
                Optional<Button> meant = meant(text, buttons);
                if (meant.isPresent()) { press(text, meant.get().action()); return; }
                if (c.state != State.CHOOSING && c.state != State.RESOLVED && best(text) < NEW_PROBLEM && knowledge.byErrorCode(text, internal).isEmpty()) {
                    say(Message.user(text));
                    say(Message.bot("Sorry, I did not understand. Please select one of these.", buttons));
                    return;
                }
            }
            say(Message.user(text));
            problem(text);
        }

        double best(String text) { return knowledge.rank(knowledge.normalize(text), internal).stream().mapToDouble(Candidate::score).findFirst().orElse(0); }

        /** Type kiya hua jawab kis button ka matlab rakhta hai. */
        Optional<Button> meant(String text, List<Button> buttons) {
            String t = knowledge.normalize(text);
            if (c.state == State.GUIDING && EXPLAIN.matcher(t).find() && buttons.contains(MORE)) return Optional.of(MORE);
            if (c.state == State.COLLECTING && UNSURE.matcher(t).find()) return Optional.of(buttons.getLast());
            for (Button b : buttons) if (knowledge.normalize(b.label()).equals(t)) return Optional.of(b);
            String first = t.split("\\W", 2)[0];
            if (first.equals("yes") || first.equals("no"))
                for (Button b : buttons) if (knowledge.normalize(b.label()).split("\\W", 2)[0].equals(first)) return Optional.of(b);
            record Scored(Button button, double score) {}
            return buttons.stream().map(b -> new Scored(b, knowledge.similarity(t, knowledge.normalize(b.label()))))
                .max(Comparator.comparingDouble(Scored::score)).filter(s -> s.score() >= LABEL).map(Scored::button);
        }

        void press(String label, String action) {
            say(Message.user(label));
            String value = action.substring(action.indexOf(':') + 1);
            switch (action.split(":", 2)[0]) {
                case "pick" -> pick(value);
                case "scr" -> screen(value);
                case "opt" -> option(label, Integer.parseInt(value));
                case "more" -> explain();
                case "none" -> escalate("Sorry, this needs the support team. I have written the ticket for you, so you do not have to type it again.");
                case "rate" -> { conversations.feedback(c.id, value.equals("yes")); bot("Thank you. Type a new problem any time."); }
                default -> throw new IllegalStateException(action);
            }
        }

        void problem(String text) {
            c.problemText = text; c.problem = null; c.errorCode = null; c.confidence = null; c.categoryId = null; c.screenId = null; c.screenSure = true;
            c.fixId = null; c.fixVersion = null; c.currentStep = 0; c.stepsShown = 0; c.tried.clear();
            Optional<Fix> coded = knowledge.byErrorCode(text, internal);
            if (coded.isPresent()) {
                c.errorCode = coded.get().errorCode(); c.confidence = "HIGH"; c.misses = 0;
                known(coded.get());
                begin(coded.get());
                return;
            }
            String q = knowledge.normalize(text);
            List<Candidate> found = knowledge.rank(q, internal);
            double top = found.isEmpty() ? 0 : found.getFirst().score(), second = found.size() < 2 ? 0 : found.get(1).score();
            boolean clear = top >= CLEAR && top - second >= GAP;
            List<Candidate> meaning = clear ? List.of() : knowledge.byMeaning(q, internal).stream().filter(x -> x.score() >= SAME_MEANING).toList();
            if (top < UNKNOWN && meaning.isEmpty()) {
                c.state = State.NEW;
                if (++c.misses > 1) escalate("Sorry, I still could not understand. I have written a ticket for the support team.");
                else bot("Sorry, I did not understand. Please type the screen name and the error message you see.");
                return;
            }
            c.misses = 0;
            if (clear) { pick(found.getFirst().problem()); c.confidence = knowledge.agreement(q, c.categoryId) >= 3 ? "HIGH" : "MEDIUM"; return; }
            c.state = State.CHOOSING; c.confidence = "LOW";
            List<Button> choices = new ArrayList<>(closest(meaning, found).stream().limit(3).map(p -> new Button(p, "pick:" + p)).toList());
            choices.add(new Button("None of these", "none"));
            say(Message.bot("I want to be sure. Which one is closest to your problem?", choices));
        }

        /** Matlab ka pehla, shabdon ka pehla, phir baaki. AI sirf options deta hai, faisla user ka. */
        List<String> closest(List<Candidate> meaning, List<Candidate> words) {
            var names = new LinkedHashSet<String>();
            if (meaning.isEmpty()) words.forEach(x -> names.add(x.problem()));
            else {
                names.add(meaning.getFirst().problem());
                if (words.getFirst().score() >= UNKNOWN) names.add(words.getFirst().problem());
                meaning.forEach(x -> names.add(x.problem()));
            }
            return List.copyOf(names);
        }

        /** Type pata chala: pehle dikhao ki aisa pehle kaise theek hua tha. */
        void known(Fix fix) {
            c.problem = fix.problem(); c.categoryId = fix.categoryId();
            Past past = knowledge.past(fix.categoryId());
            if (past.total() > 0) say(new Message("BOT", "PAST", null, List.of(), null, past));
        }

        void pick(String problem) {
            List<Fix> fixes = knowledge.approvedFor(problem, internal);
            if (fixes.isEmpty()) { changed(); return; }
            known(fixes.getFirst());
            String text = knowledge.normalize(c.problemText);
            List<String> own = new ArrayList<>(List.of(knowledge.normalize(problem)));
            fixes.forEach(f -> f.phrases().forEach(p -> own.add(knowledge.normalize(p))));
            Optional<Fix> hit = fixes.stream().filter(f -> { String s = knowledge.normalize(f.screen()); return text.contains(s) && own.stream().noneMatch(o -> o.contains(s)); }).findFirst()
                .or(() -> fixes.stream().filter(f -> Objects.equals(f.screenId(), c.helpScreenId)).findFirst());
            if (hit.isPresent() || fixes.size() == 1) { begin(hit.orElse(fixes.getFirst())); return; }
            c.state = State.COLLECTING;
            List<Button> screens = new ArrayList<>(fixes.stream().map(f -> new Button(f.screen(), "scr:" + f.id())).toList());
            screens.add(new Button("Not sure", "scr:unsure"));
            say(Message.bot("Which screen are you on?", screens));
        }

        void screen(String value) {
            List<Fix> fixes = knowledge.approvedFor(c.problem, internal);
            boolean unsure = value.equals("unsure");
            Optional<Fix> fix = fixes.stream().filter(f -> unsure || String.valueOf(f.id()).equals(value)).findFirst();
            if (fix.isEmpty()) { changed(); return; }
            if (unsure) bot("No problem. We will start with the most common screen: " + fix.get().screen() + ".");
            c.screenSure = !unsure;
            begin(fix.get());
        }

        void begin(Fix fix) {
            c.fixId = fix.id(); c.fixVersion = fix.version(); c.screenId = fix.screenId();
            show(fix, 1);
        }

        void show(Fix fix, int no) {
            Step step = fix.steps().get(no - 1);
            c.state = State.GUIDING; c.currentStep = no; c.stepsShown++;
            List<Button> buttons = new ArrayList<>();
            for (int i = 0; i < step.options().size(); i++) buttons.add(new Button(step.options().get(i).label(), "opt:" + i));
            if (step.explanation() != null) buttons.add(MORE);
            say(new Message("BOT", "STEP", null, buttons, new StepView(c.stepsShown, c.stepsShown - 1 + longest(fix, no), step.instruction(), step.question()), null));
        }

        int longest(Fix fix, int no) {
            return 1 + fix.steps().get(no - 1).options().stream().map(Option::next).filter(n -> n.matches("\\d+")).mapToInt(Integer::parseInt)
                .filter(n -> n > no && n <= fix.steps().size()).map(n -> longest(fix, n)).max().orElse(0);
        }

        Optional<Fix> current() { return ChatService.this.current(c, internal); }

        void changed() {
            c.state = State.NEW;
            bot("This fix was changed by the team just now. Please type your problem again.");
        }

        void explain() {
            Optional<Fix> fix = current();
            if (fix.isEmpty()) { changed(); return; }
            Step step = fix.get().steps().get(c.currentStep - 1);
            List<Button> buttons = new ArrayList<>();
            for (int i = 0; i < step.options().size(); i++) buttons.add(new Button(step.options().get(i).label(), "opt:" + i));
            say(Message.explain(step.explanation() + "\n\n" + step.question(), buttons));
        }

        void option(String label, int index) {
            Optional<Fix> fix = current();
            if (fix.isEmpty()) { changed(); return; }
            Step step = fix.get().steps().get(c.currentStep - 1);
            c.tried.add(step.instruction() + " Answer: " + label);
            String next = step.options().get(index).next();
            switch (next) {
                case "DONE" -> {
                    c.state = State.RESOLVED;
                    bot("Very good, the problem is solved. No ticket is needed.\nWas this help useful?", new Button("Yes, useful", "rate:yes"), new Button("Not useful", "rate:no"));
                }
                case "FAIL" -> escalate("Sorry, this needs the support team. I have written the ticket for you, so you do not have to type it again.");
                default -> show(fix.get(), Integer.parseInt(next));
            }
        }

        void escalate(String text) {
            bot(text);
            Optional<Fix> fix = current();
            List<String> lines = new ArrayList<>(List.of("Problem: " + c.problemText));
            fix.ifPresent(f -> { lines.add("Type: " + f.type()); lines.add("Screen: " + (c.screenSure ? f.screen() : "not sure")); });
            lines.add("Steps already tried:");
            if (c.tried.isEmpty()) lines.add("None");
            for (int i = 0; i < c.tried.size(); i++) lines.add((i + 1) + ". " + c.tried.get(i));
            lines.add("Please add: " + fix.map(Fix::checklist).filter(x -> !x.isBlank()).orElse("Screen name, error screenshot"));
            say(Message.draft(String.join("\n", lines)));
            c.state = State.ESCALATED;
        }
    }
}
