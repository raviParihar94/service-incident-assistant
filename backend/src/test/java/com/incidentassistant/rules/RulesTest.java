package com.incidentassistant.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** A mistake in the file must stop the start. Otherwise a rule for danger could disappear without anybody noticing. */
class RulesTest {
    private static String file() throws IOException {
        return new ClassPathResource("rules.yml")
                .getContentAsString(StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
    }

    private static void assertRefused(String before, String after, String message) throws IOException {
        String file = file();
        assertThat(file).contains(before);
        assertThatThrownBy(() -> Rules.read(file.replace(before, after)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("rules.yml")
                .hasMessageContaining(message);
    }

    @Test
    void theFileOfTheAppIsRead() {
        Rules rules = Rules.get();
        assertThat(rules.safety().danger().words().foundIn("one more fire today"))
                .isTrue();
        assertThat(rules.safety().danger().words().foundIn("he was fired")).isFalse();
        assertThat(rules.search().limits().sameMeaning()).isEqualTo(0.5);
    }

    @Test
    void aNewWordInTheFileIsUsed() throws IOException {
        Rules rules = Rules.read(file().replace("fire smoke burning", "fire smoke tsunami burning"));
        assertThat(rules.safety().danger().words().foundIn("a tsunami comes")).isTrue();
    }

    @Test
    void aMissingRuleIsRefused() throws IOException {
        assertRefused("    damage:", "    # damage:", "damage");
    }

    @Test
    void aMisspelledNameIsRefused() throws IOException {
        assertRefused("    same-meaning:", "    same-meening:", "same-me");
    }

    @Test
    void aRuleThatAppearsTwiceIsRefused() throws IOException {
        assertRefused("    same-meaning: 0.5", "    same-meaning: 0.5\n    same-meaning: 0.6", "same-meaning");
    }

    @Test
    void anEmptyListIsRefused() {
        assertThatThrownBy(() -> new Words("  ")).hasMessageContaining("at least one word");
        assertThatThrownBy(() -> new Sentences(List.of())).hasMessageContaining("at least one sentence");
    }

    @Test
    void theMessageSaysWhereTheMistakeIs() throws IOException {
        String file = file().replaceFirst("    damage: .*", "    damage:");
        assertThatThrownBy(() -> Rules.read(file))
                .hasMessage("There is a mistake in rules.yml at safety > danger > damage:"
                        + " A list needs at least one word.");
    }

    @Test
    void anAnswerMustNotBeEmpty() throws IOException {
        String answer = "answer: I understand that this is annoying.";
        assertThatThrownBy(() -> Rules.read(file().replaceFirst(answer + ".*", "answer:")))
                .hasMessageContaining("needs an answer");
    }

    @Test
    void aSentenceThatFitsEverythingIsRefused() {
        assertThatThrownBy(() -> new Sentences(List.of("on fire", "(smoke)?"))).hasMessageContaining("(smoke)?");
    }

    @Test
    void aBrokenSentenceIsRefused() throws IOException {
        assertRefused("- got current", "- (got current", "(got current");
    }

    @Test
    void aLimitOutsideZeroToOneIsRefused() throws IOException {
        assertRefused("same-meaning: 0.5", "same-meaning: 50", "same-meaning");
    }

    /** YAML reads a bare "no" as false. Here it has to stay a word. */
    @Test
    void yesAndNoStayWords() {
        assertThat(Rules.get().replies().refuse().contains("no")).isTrue();
        assertThat(Rules.get().replies().agree().contains("yes")).isTrue();
    }
}
