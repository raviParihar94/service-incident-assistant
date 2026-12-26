package com.incidentassistant.chat;

import com.incidentassistant.observe.Answered;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Turns the state of a chat after a request into one entry for the request log. */
final class ChatDescription {
    private static final int CLOSEST = 5;

    private ChatDescription() {}

    static Answered of(ChatView view) {
        List<Message> messages = view.messages();
        int asked = lastFromUser(messages);
        List<Message> replies = messages.subList(asked + 1, messages.size());
        String question = asked < 0 ? null : messages.get(asked).text();
        return new Answered(
                view.id(),
                question,
                replies.stream().map(ChatDescription::text).collect(Collectors.joining("\n")),
                details(view));
    }

    /** Only the simpler words that the AI added. The question stays the one that the user asked before. */
    static Answered ofSimplerWords(ChatView view) {
        Answered answered = of(view);
        String added = view.messages().getLast().text();
        return new Answered(view.id(), answered.question(), added, answered.details());
    }

    private static Answered.Details details(ChatView view) {
        Solution solution = view.solution();
        return new Answered.Details(
                view.state().name(),
                solution == null ? null : solution.problem(),
                solution == null ? null : solution.type(),
                solution == null ? null : solution.match(),
                view.messages().getLast().buttons().stream().map(Button::label).toList(),
                view.matches().stream()
                        .limit(CLOSEST)
                        .map(Answered.Incident::of)
                        .toList());
    }

    private static int lastFromUser(List<Message> messages) {
        for (int i = messages.size() - 1; i >= 0; i--) if (messages.get(i).fromUser()) return i;
        return -1;
    }

    private static String text(Message message) {
        if (message.step() != null)
            return "Step " + message.step().no() + ": " + message.step().instruction() + " "
                    + message.step().question();
        if (message.past() != null) return solvedBefore(message);
        return message.text();
    }

    private static String solvedBefore(Message message) {
        String mostUsed = message.past().items().stream()
                .findFirst()
                .map(item -> ": " + item.solution())
                .orElse("");
        return Stream.of("Solved before in " + message.past().total() + " incidents", mostUsed)
                .collect(Collectors.joining());
    }
}
