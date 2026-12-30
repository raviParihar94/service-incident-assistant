package com.incidentassistant.ai;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The search gets much worse if a model does not get its own form of text. Nothing else would show the mistake. */
class PromptStyleTest {
    @Test
    void everyModelGetsTheFormItWasTrainedWith() {
        assertThat(PromptStyle.of("embeddinggemma").question("irn")).isEqualTo("task: search result | query: irn");
        assertThat(PromptStyle.of("embeddinggemma:300m").document("irn")).isEqualTo("title: none | text: irn");
        assertThat(PromptStyle.of("nomic-embed-text").question("irn")).isEqualTo("search_query: irn");
        assertThat(PromptStyle.of("nomic-embed-text:latest").document("irn")).isEqualTo("search_document: irn");
    }

    @Test
    void anUnknownModelGetsTheTextAsItIs() {
        assertThat(PromptStyle.of("other").question("irn")).isEqualTo("irn");
        assertThat(PromptStyle.of("other").document("irn")).isEqualTo("irn");
    }
}
