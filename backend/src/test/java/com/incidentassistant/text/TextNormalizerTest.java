package com.incidentassistant.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class TextNormalizerTest {
    @Test
    void replacesOnlyWholeGlossaryWords() {
        assertThat(TextNormalizer.normalize("Bill shows NIL for billing", Map.of("bill", "invoice", "nil", "zero")))
                .isEqualTo("invoice shows zero for billing");
    }

    @Test
    void flatKeepsErrorCodesAsOneWord() {
        assertThat(TextNormalizer.flat("ERR-200, on Invoice!")).isEqualTo(" err-200 on invoice ");
    }
}
