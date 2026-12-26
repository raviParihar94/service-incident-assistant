package com.incidentassistant.matching;

import com.incidentassistant.fix.FixRepository;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Search by similar words. Tolerates spelling mistakes. */
@Repository
public class WordSearch {
    private final JdbcClient jdbc;

    WordSearch(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public double similarity(String a, String b) {
        return jdbc.sql("select similarity(:a, :b)")
                .param("a", a)
                .param("b", b)
                .query(Double.class)
                .single();
    }

    List<Candidate> rank(String question, boolean internal) {
        return jdbc.sql("""
                select min(f.problem) as problem, max(similarity(p, :question)) as score
                from fixes f cross join lateral unnest(f.search_phrases) p
                where""" + FixRepository.VISIBLE + "group by lower(f.problem) order by score desc, problem")
                .param("question", question)
                .param("internal", internal)
                .query((rs, i) -> new Candidate(rs.getString("problem"), rs.getDouble("score")))
                .list();
    }
}
