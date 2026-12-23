package com.incidentassistant.quality;

import com.incidentassistant.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

/**
 * Asli Ollama ke saath naap, search badalte waqt chalane ke liye. Naam mein "Test" nahi hai, isliye aam build mein nahi chalta:
 * mvn test -Dtest=MeasureWithOllama (akela chalao: LocalAiTest ke nakli numbers usi database mein hote hain)
 */
@TestPropertySource(properties = "app.ai.enabled=true")
class MeasureWithOllama extends ApiTest {
    @Autowired AccuracyService accuracy;

    @Test
    void printTuneQuestions() throws InterruptedException {
        String missing = "select count(*) from tickets t where not exists (select 1 from phrase_vectors v where v.phrase = t.clean_text)";
        for (int i = 0; i < 300 && jdbc.sql(missing).query(Integer.class).single() > 0; i++) Thread.sleep(100);
        AccuracyReport report = accuracy.measure(QuestionSet.TUNE);
        report.answers().forEach(a -> System.out.printf("MEASURE %-8s %-26s %-45s %s%n", a.outcome(), a.expected(), a.question(), a.answered()));
        System.out.printf("MEASURE accuracy=%d relevance=%d correct=%d offered=%d missed=%d wrong=%d ai=%s%n", report.accuracy(),
            report.relevance(), report.correct(), report.offered(), report.missed(), report.wrong(), report.aiUsed());
    }
}
