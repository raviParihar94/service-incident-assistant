package com.incidentassistant.quality;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.fix.Fix;
import com.incidentassistant.incident.IncidentRepository;
import com.incidentassistant.incident.SimilarIncident;
import com.incidentassistant.matching.MatchResult;
import com.incidentassistant.matching.ProblemMatcher;
import com.incidentassistant.matching.SimilarIncidents;
import com.incidentassistant.text.TextNormalizer;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Measures with a real Ollama how often the closest incidents describe the same problem, not only the same type. The
 * name has no "Test", so a normal build skips it: mvn test -Dtest=MeasureSearch
 */
@SpringBootTest(
        properties = {
            "app.users.dealer.password=t1",
            "app.users.team.password=t2",
            "app.users.approver.password=t3",
            "app.ai.enabled=true"
        })
class MeasureSearch {
    /** Its own database, because the other tests count the incidents of the small demo. */
    @ServiceConnection
    static final PostgreSQLContainer DB = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg17").asCompatibleSubstituteFor("postgres"));

    static {
        DB.start();
    }

    @Autowired
    JdbcClient jdbc;

    @Autowired
    ProblemMatcher matcher;

    @Autowired
    SimilarIncidents similar;

    @Autowired
    IncidentRepository incidents;

    @Autowired
    MeaningEncoder encoder;

    @Autowired
    TextNormalizer normalizer;

    @Test
    void measure() throws Exception {
        jdbc.sql("delete from tickets where ticket_no not like 'SIM-%'").update(); // they have no label
        String missing = "select count(*) from tickets t where 2 > (select count(*) from phrase_vectors v"
                + " where v.phrase in (t.clean_text, t.full_text)) and t.full_text is distinct from t.clean_text";
        while (jdbc.sql(missing).query(Integer.class).single() > 0) Thread.sleep(200);
        report("as in the chat", q -> similar.find(q.text(), typeOf(q.text())));
        report("by words only", q -> incidents.similarByWords(normalizer.normalize(q.text()), null));
        report("by meaning only", q -> byMeaning(q.text()));
    }

    private Long typeOf(String text) {
        return switch (matcher.match(text, false)) {
            case MatchResult.ErrorCode(Fix fix) -> fix.categoryId();
            case MatchResult.Clear(String problem) ->
                jdbc.sql("select category_id from fixes where problem = ? limit 1")
                        .param(problem)
                        .query(Long.class)
                        .single();
            case MatchResult.NoFix(long categoryId, String _) -> categoryId;
            case MatchResult.Choices _, MatchResult.Unknown _ -> null;
        };
    }

    private List<SimilarIncident> byMeaning(String text) {
        float[] vector = encoder.encodeQuestion(normalizer.normalize(text)).orElseThrow();
        return incidents.similarByMeaning(Arrays.toString(vector), encoder.modelName(), null);
    }

    private static void report(String name, Function<PracticeQuestion, List<SimilarIncident>> search) throws Exception {
        for (String set : List.of("T", "C")) {
            List<PracticeQuestion> questions = PracticeQuestion.all().stream()
                    .filter(q -> q.set().equals(set))
                    .toList();
            int first = 0;
            int found = 0;
            int same = 0;
            int type = 0;
            for (PracticeQuestion q : questions) {
                List<SimilarIncident> top = search.apply(q).stream().limit(5).toList();
                List<Boolean> right = top.stream()
                        .map(i -> i.ticketNo().startsWith(q.sameProblem()))
                        .toList();
                if (!right.isEmpty() && right.getFirst()) first++;
                if (right.contains(true)) found++;
                same += (int) right.stream().filter(r -> r).count();
                type += (int)
                        top.stream().filter(i -> i.type().equals(q.type())).count();
                if (name.startsWith("as in") && !right.contains(true))
                    System.out.printf(
                            "MISS %s %s | %s -> %s%n",
                            set,
                            q.sameProblem(),
                            q.text(),
                            top.stream()
                                    .map(i -> i.ticketNo() + " " + i.title())
                                    .limit(2)
                                    .toList());
            }
            int n = questions.size();
            System.out.printf(
                    "SEARCH %-16s %s n=%d | first is the same problem %d%% | in the top 5 %d%%"
                            + " | of the 5: same problem %d%%, same type %d%%%n",
                    name, set, n, 100 * first / n, 100 * found / n, 100 * same / (5 * n), 100 * type / (5 * n));
        }
    }
}
