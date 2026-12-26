package com.incidentassistant.ai;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.stereotype.Component;

@Component
class OllamaStepRewriter implements StepRewriter {
    private static final String RULES = """
        You help staff of a vehicle service centre who know only simple English.
        Rewrite the approved step in very simple English, in 1 to 3 short sentences.
        Use only what is written in the approved step. Do not add any new step, button, menu, number, reason or promise.
        If the user asked something that the approved step does not answer, say: "This step does not tell that."
        Reply with the sentences only.""";

    private final OllamaClient ollama;
    private final AiSettings settings;

    OllamaStepRewriter(OllamaClient ollama, AiSettings settings) {
        this.ollama = ollama;
        this.settings = settings;
    }

    @Override
    public boolean enabled() {
        return settings.enabled() && settings.simpleWords();
    }

    @Override
    public String modelName() {
        return settings.chatModel();
    }

    @Override
    public Optional<String> rewrite(String instruction, String explanation, String question) {
        if (!settings.simpleWords()) return Optional.empty();
        String source = instruction + "\n" + explanation;
        String asked = question == null ? "" : "\n\nUser asked: " + question;
        var request = OllamaApi.ChatRequest.builder(settings.chatModel()).stream(false)
                .keepAlive("30m")
                .options(Map.of("temperature", 0, "num_ctx", 2048, "num_predict", 120))
                .messages(List.of(
                        message(OllamaApi.Message.Role.SYSTEM, RULES),
                        message(OllamaApi.Message.Role.USER, "Approved step:\n" + source + asked)))
                .build();
        return ollama.chat(AiCall.Purpose.SIMPLER_WORDS, request)
                .map(String::strip)
                .filter(answer -> AnswerGuard.isSafe(answer, source));
    }

    private static OllamaApi.Message message(OllamaApi.Message.Role role, String text) {
        return OllamaApi.Message.builder(role).content(text).build();
    }
}
