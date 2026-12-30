package com.incidentassistant.ai;

import java.util.stream.Stream;

/** The words that a model needs around a text to know whether it is a question or a stored text. See its model card. */
enum PromptStyle {
    GEMMA("embeddinggemma", "task: search result | query: ", "title: none | text: "),
    NOMIC("nomic-embed-text", "search_query: ", "search_document: "),
    PLAIN("", "", "");

    private final String model;
    private final String beforeQuestion;
    private final String beforeDocument;

    PromptStyle(String model, String beforeQuestion, String beforeDocument) {
        this.model = model;
        this.beforeQuestion = beforeQuestion;
        this.beforeDocument = beforeDocument;
    }

    static PromptStyle of(String modelName) {
        return Stream.of(values())
                .filter(style -> modelName.startsWith(style.model))
                .findFirst()
                .orElse(PLAIN);
    }

    String question(String text) {
        return beforeQuestion + text;
    }

    String document(String text) {
        return beforeDocument + text;
    }
}
