package com.incidentassistant.matching;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.fix.FixRepository;
import com.incidentassistant.matching.Meanings.TypeCandidate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Search by meaning, for when the words differ. Empty when the AI is off. */
@Repository
class MeaningSearch {
    /**
     * The fix of each type that this user may see. If a type has several problems, tickets cannot tell which one
     * is meant.
     */
    private static final String TYPE_PROBLEMS = """
        select f.category_id, min(f.problem) as problem, count(distinct lower(f.problem)) as problems from fixes f
        where""" + FixRepository.VISIBLE + "group by f.category_id";

    private static final String SCORE = "max(1 - (v.embedding <=> cast(:vector as vector)))";

    private final JdbcClient jdbc;
    private final MeaningEncoder encoder;
    private final PhraseVectors vectors;

    MeaningSearch(JdbcClient jdbc, MeaningEncoder encoder, PhraseVectors vectors) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.vectors = vectors;
    }

    Optional<Meanings> find(String question, boolean internal) {
        if (!vectors.ready()) return Optional.empty();
        return encoder.encodeQuestion(question)
                .map(Arrays::toString)
                .map(vector -> new Meanings(problems(vector, internal), noFixTypes(vector, internal)));
    }

    /** The phrases of the fix itself, and the words of past tickets of the same type. */
    private List<Candidate> problems(String vector, boolean internal) {
        return search("""
                select min(s.problem) as problem, %s as score from (
                  select f.problem, p as phrase from fixes f cross join lateral unnest(f.search_phrases) p where %s
                  union all
                  select x.problem, t.clean_text from tickets t join (%s) x on x.category_id = t.category_id and
                    x.problems = 1) s
                join phrase_vectors v on v.phrase = s.phrase and v.model = :model
                group by lower(s.problem) order by score desc,
                  problem""".formatted(SCORE, FixRepository.VISIBLE, TYPE_PROBLEMS), vector, internal)
                .query((rs, i) -> new Candidate(rs.getString("problem"), rs.getDouble("score")))
                .list();
    }

    private List<TypeCandidate> noFixTypes(String vector, boolean internal) {
        return search("""
                select c.id, c.name, %s as score from tickets t join categories c on c.id = t.category_id
                join phrase_vectors v on v.phrase = t.clean_text and v.model = :model
                where c.id not in (select category_id from (%s) x) group by c.id, c.name order by score desc,
                  c.name""".formatted(SCORE, TYPE_PROBLEMS), vector, internal)
                .query((rs, i) -> new TypeCandidate(rs.getLong("id"), rs.getString("name"), rs.getDouble("score")))
                .list();
    }

    private JdbcClient.StatementSpec search(String sql, String vector, boolean internal) {
        return jdbc.sql(sql)
                .param("vector", vector)
                .param("model", encoder.modelName())
                .param("internal", internal);
    }
}
