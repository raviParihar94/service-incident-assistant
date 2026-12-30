package com.incidentassistant.ai;

import com.incidentassistant.ai.AiCall.Purpose;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Talks to the local Ollama. After a failure it waits before trying again, so the chat does not become slow. */
@Component
class OllamaClient {
    private static final Logger LOG = LoggerFactory.getLogger(OllamaClient.class);

    /** The number of tokens is missing if the model does not report it. */
    private record Answer<T>(T content, Integer input, Integer output) {}

    private final AiSettings settings;
    private final AiCallListener listener;
    private final OllamaApi quick;
    private final OllamaApi slow;
    private volatile Instant pausedUntil = Instant.MIN;

    OllamaClient(AiSettings settings, AiCallListener listener) {
        this.listener = listener;
        this.settings = settings;
        this.quick = connect(settings.url(), Duration.ofSeconds(8));
        this.slow = connect(settings.url(), Duration.ofSeconds(30));
    }

    Optional<List<float[]>> embed(Purpose purpose, OllamaApi.EmbeddingsRequest request) {
        return attempt(purpose, request.model(), () -> {
            var answer = quick.embed(request);
            return new Answer<>(answer.embeddings(), answer.promptEvalCount(), 0);
        });
    }

    Optional<String> chat(Purpose purpose, OllamaApi.ChatRequest request) {
        return attempt(purpose, request.model(), () -> {
            var answer = slow.chat(request);
            return new Answer<>(answer.message().content(), answer.promptEvalCount(), answer.evalCount());
        });
    }

    private <T> Optional<T> attempt(Purpose purpose, String model, Supplier<Answer<T>> call) {
        if (!settings.enabled() || Instant.now().isBefore(pausedUntil)) return Optional.empty();
        long start = System.nanoTime();
        try {
            Answer<T> answer = call.get();
            listener.on(new AiCall(
                    purpose, model, orZero(answer.input()), orZero(answer.output()), millisSince(start), true, false));
            return Optional.ofNullable(answer.content());
        } catch (RuntimeException e) {
            listener.on(new AiCall(purpose, model, 0, 0, millisSince(start), false, false));
            pausedUntil = Instant.now().plus(settings.retryAfter());
            LOG.warn(
                    "Local AI not available, chat continues without it: {}",
                    e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private static int orZero(Integer tokens) {
        return tokens == null ? 0 : tokens;
    }

    private static int millisSince(long start) {
        return (int) ((System.nanoTime() - start) / 1_000_000);
    }

    private static OllamaApi connect(String url, Duration wait) {
        var http = new SimpleClientHttpRequestFactory();
        http.setConnectTimeout(Duration.ofSeconds(1));
        http.setReadTimeout(wait);
        return OllamaApi.builder()
                .baseUrl(url)
                .restClientBuilder(RestClient.builder().requestFactory(http))
                .build();
    }
}
