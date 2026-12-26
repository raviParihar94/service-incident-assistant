package com.incidentassistant.ai;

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

    private final AiSettings settings;
    private final OllamaApi quick;
    private final OllamaApi slow;
    private volatile Instant pausedUntil = Instant.MIN;

    OllamaClient(AiSettings settings) {
        this.settings = settings;
        this.quick = connect(settings.url(), Duration.ofSeconds(8));
        this.slow = connect(settings.url(), Duration.ofSeconds(30));
    }

    Optional<List<float[]>> embed(OllamaApi.EmbeddingsRequest request) {
        return attempt(() -> quick.embed(request).embeddings());
    }

    Optional<String> chat(OllamaApi.ChatRequest request) {
        return attempt(() -> slow.chat(request).message().content());
    }

    private <T> Optional<T> attempt(Supplier<T> call) {
        if (!settings.enabled() || Instant.now().isBefore(pausedUntil)) return Optional.empty();
        try {
            return Optional.ofNullable(call.get());
        } catch (RuntimeException e) {
            pausedUntil = Instant.now().plus(settings.retryAfter());
            LOG.warn(
                    "Local AI not available, chat continues without it: {}",
                    e.getClass().getSimpleName());
            return Optional.empty();
        }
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
