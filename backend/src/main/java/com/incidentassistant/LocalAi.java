package com.incidentassistant;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Apne computer ke Ollama se baat. AI band ho ya galti kare to khaali jawab aata hai aur chat bina AI ke chalti rehti hai. */
@Component
class LocalAi {
    @ConfigurationProperties("app.ai")
    record Settings(boolean enabled, boolean simpleWords, String url, String embedModel, String chatModel, @DefaultValue("30s") Duration retryAfter) {}

    private static final Logger LOG = LoggerFactory.getLogger(LocalAi.class);
    private static final Pattern NUMBER = Pattern.compile("[\\w-]*\\d[\\w-]*");
    private static final Pattern LINK = Pattern.compile("(?i)https?:|www\\.|\\S+@\\S+");
    private static final String RULES = """
        You help staff of a vehicle service centre who know only simple English.
        Rewrite the approved step in very simple English, in 1 to 3 short sentences.
        Use only what is written in the approved step. Do not add any new step, button, menu, number, reason or promise.
        If the user asked something that the approved step does not answer, say: "This step does not tell that."
        Reply with the sentences only.""";

    private final Settings settings;
    private final OllamaApi quick, slow;
    private volatile Instant pausedUntil = Instant.MIN;

    LocalAi(Settings settings) {
        this.settings = settings;
        this.quick = client(settings.url(), Duration.ofSeconds(8));
        this.slow = client(settings.url(), Duration.ofSeconds(30));
    }

    private static OllamaApi client(String url, Duration wait) {
        var http = new SimpleClientHttpRequestFactory();
        http.setConnectTimeout(Duration.ofSeconds(1));
        http.setReadTimeout(wait);
        return OllamaApi.builder().baseUrl(url).restClientBuilder(RestClient.builder().requestFactory(http)).build();
    }

    boolean enabled() { return settings.enabled(); }
    String embedModel() { return settings.embedModel(); }
    String chatModel() { return settings.chatModel(); }

    /** nomic model ko batana padta hai ki text sawaal hai ya jawaab wala vaakya. */
    Optional<List<float[]>> phrases(List<String> texts) { return embed(texts.stream().map(t -> "search_document: " + t).toList()); }
    Optional<float[]> question(String text) { return embed(List.of("search_query: " + text)).map(List::getFirst); }

    private Optional<List<float[]>> embed(List<String> input) {
        return attempt(() -> quick.embed(new OllamaApi.EmbeddingsRequest(settings.embedModel(), input, "30m", Map.of(), true, null)).embeddings())
            .filter(v -> v.size() == input.size());
    }

    Optional<String> simpleWords(String instruction, String explanation, String question) {
        if (!settings.simpleWords()) return Optional.empty();
        String source = instruction + "\n" + explanation;
        String user = "Approved step:\n" + source + (question == null ? "" : "\n\nUser asked: " + question);
        var request = OllamaApi.ChatRequest.builder(settings.chatModel()).stream(false).keepAlive("30m")
            .options(Map.of("temperature", 0, "num_ctx", 2048, "num_predict", 120))
            .messages(List.of(message(OllamaApi.Message.Role.SYSTEM, RULES), message(OllamaApi.Message.Role.USER, user))).build();
        return attempt(() -> slow.chat(request).message().content()).map(String::strip).filter(t -> safe(t, source));
    }

    private static OllamaApi.Message message(OllamaApi.Message.Role role, String text) { return OllamaApi.Message.builder(role).content(text).build(); }

    /** AI ne koi naya number, code ya link jod diya ho to uska jawab nahi dikhate. */
    static boolean safe(String answer, String source) {
        if (answer.isBlank() || answer.length() > 500 || LINK.matcher(answer).find()) return false;
        Set<String> known = new HashSet<>();
        NUMBER.matcher(source.toLowerCase()).results().forEach(m -> known.add(m.group()));
        return NUMBER.matcher(answer.toLowerCase()).results().allMatch(m -> known.contains(m.group()));
    }

    private <T> Optional<T> attempt(Supplier<T> call) {
        if (!settings.enabled() || Instant.now().isBefore(pausedUntil)) return Optional.empty();
        try {
            return Optional.ofNullable(call.get());
        } catch (RuntimeException e) {
            pausedUntil = Instant.now().plus(settings.retryAfter());
            LOG.warn("Local AI not available, chat continues without it: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
