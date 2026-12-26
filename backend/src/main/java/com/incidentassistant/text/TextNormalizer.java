package com.incidentassistant.text;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Replaces different words for the same thing, such as "bill" and "invoice". The words come from the glossary
 * table.
 */
@Component
public class TextNormalizer {
    private static final Pattern WORD = Pattern.compile("[a-z]+");

    private final JdbcClient jdbc;

    TextNormalizer(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public String normalize(String text) {
        return normalize(text, glossary());
    }

    static String normalize(String text, Map<String, String> glossary) {
        return WORD.matcher(text.toLowerCase(Locale.ROOT))
                .replaceAll(m -> Matcher.quoteReplacement(glossary.getOrDefault(m.group(), m.group())));
    }

    /** For matching whole words: " err-200 on invoice " */
    public static String flat(String text) {
        return " "
                + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]+", " ").strip() + " ";
    }

    private Map<String, String> glossary() {
        Map<String, String> words = new HashMap<>();
        jdbc.sql("select word, meaning from glossary").query(rs -> {
            words.put(rs.getString("word"), rs.getString("meaning"));
        });
        return words;
    }
}
