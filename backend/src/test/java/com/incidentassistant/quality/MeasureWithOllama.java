package com.incidentassistant.quality;

import com.incidentassistant.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

/**
 * Measures with a real Ollama while changing the search. The name has no "Test", so a normal build skips it:
 * mvn test -Dtest=MeasureWithOllama (run it alone: LocalAiTest leaves fake numbers in the same database)
 */
@TestPropertySource(properties = "app.ai.enabled=true")
class MeasureWithOllama extends ApiTest {
    @Autowired
    AccuracyService accuracy;

    @Test
    void printTuneQuestions() throws InterruptedException {
        String missing = "select count(*) from tickets t where 2 > (select count(*) from phrase_vectors v"
                + " where v.phrase in (t.clean_text, t.full_text)) and t.full_text is distinct from t.clean_text";
        for (int i = 0; i < 300 && jdbc.sql(missing).query(Integer.class).single() > 0; i++) Thread.sleep(100);
        AccuracyReport report = accuracy.measure(QuestionSet.TUNE);
        report.answers()
                .forEach(a -> System.out.printf(
                        "MEASURE %-8s %-26s %-45s %s%n", a.outcome(), a.expected(), a.question(), a.answered()));
        System.out.printf(
                "MEASURE accuracy=%d relevance=%d correct=%d offered=%d missed=%d wrong=%d ai=%s%n",
                report.accuracy(),
                report.relevance(),
                report.correct(),
                report.offered(),
                report.missed(),
                report.wrong(),
                report.aiUsed());
    }
}
