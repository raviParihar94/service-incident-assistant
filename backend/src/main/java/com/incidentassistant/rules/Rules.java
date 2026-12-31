package com.incidentassistant.rules;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.resolver.Resolver;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

/**
 * Everything from rules.yml. Read once, at the start. A mistake in the file stops the start, because a safety rule must
 * not disappear silently.
 */
public record Rules(SafetyRules safety, ReplyRules replies, SearchRules search, ClosingNoteRules closingNotes) {
    private static final String FILE = "rules.yml";
    private static final Rules OF_THE_APP = read(content());

    public static Rules get() {
        return OF_THE_APP;
    }

    static Rules read(String yaml) {
        try {
            Map<String, Object> content = parser().load(yaml);
            return JsonMapper.builder()
                    .propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
                    .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                    .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
                    .build()
                    .convertValue(content, Rules.class);
        } catch (YAMLException e) {
            throw new IllegalStateException("There is a mistake in " + FILE + ": " + e.getMessage(), e);
        } catch (JacksonException e) {
            throw new IllegalStateException("There is a mistake in " + FILE + place(e) + ": " + reason(e), e);
        }
    }

    /** Such as " at safety > danger > damage". */
    private static String place(JacksonException e) {
        String names = e.getPath().stream()
                .map(JacksonException.Reference::getPropertyName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" > "));
        return names.isEmpty() ? "" : " at " + names;
    }

    /** The checks in this package explain a mistake better than the reader of the file does. */
    private static String reason(JacksonException e) {
        return e.getCause() instanceof IllegalArgumentException own ? own.getMessage() : e.getOriginalMessage();
    }

    /** Leaves every value as text. Otherwise YAML turns the word "no" into false. */
    private static Yaml parser() {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        DumperOptions unused = new DumperOptions();
        Resolver onlyText = new Resolver() {
            @Override
            protected void addImplicitResolvers() {
                // no types
            }
        };
        return new Yaml(new SafeConstructor(options), new Representer(unused), unused, options, onlyText);
    }

    private static String content() {
        try (InputStream file = Rules.class.getResourceAsStream("/" + FILE)) {
            if (file == null) throw new IllegalStateException(FILE + " is missing.");
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
