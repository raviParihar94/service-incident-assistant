package com.incidentassistant.matching;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.fix.FixRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Matlab se search: shabd alag hon tab bhi. AI band ho to khaali list deta hai. */
@Repository
class MeaningSearch {
    private final JdbcClient jdbc;
    private final MeaningEncoder encoder;

    MeaningSearch(JdbcClient jdbc, MeaningEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    /** Pehla sawaal dheema na ho, isliye vaakyon ke numbers start par hi bana lete hain. */
    @EventListener(ApplicationReadyEvent.class)
    void warmUp() {
        if (encoder.enabled()) Thread.startVirtualThread(this::encodeNewPhrases);
    }

    List<Candidate> rank(String question, boolean internal) {
        if (!encoder.enabled() || !encodeNewPhrases()) return List.of();
        return encoder.encodeQuestion(question).map(vector -> jdbc.sql("""
                select min(f.problem) as problem, max(1 - (v.embedding <=> cast(:vector as vector))) as score
                from fixes f cross join lateral unnest(f.search_phrases) p
                join phrase_vectors v on v.phrase = p and v.model = :model
                where""" + FixRepository.VISIBLE + "group by lower(f.problem) order by score desc, problem")
            .param("vector", Arrays.toString(vector)).param("model", encoder.modelName()).param("internal", internal)
            .query((rs, i) -> new Candidate(rs.getString("problem"), rs.getDouble("score"))).list()).orElse(List.of());
    }

    /** Naye approved vaakyon ke numbers banata hai; pehle se bane hon to kuch nahi karta. */
    private boolean encodeNewPhrases() {
        List<String> missing = jdbc.sql("""
                select distinct p from fixes f cross join lateral unnest(f.search_phrases) p
                where f.status = 'APPROVED'
                  and not exists (select 1 from phrase_vectors v where v.phrase = p and v.model = :model) limit 200""")
            .param("model", encoder.modelName()).query(String.class).list();
        if (missing.isEmpty()) return true;
        var vectors = encoder.encodePhrases(missing);
        if (vectors.isEmpty()) return false;
        for (int i = 0; i < missing.size(); i++)
            jdbc.sql("""
                    insert into phrase_vectors(phrase, model, embedding) values (:phrase, :model, cast(:vector as vector))
                    on conflict do nothing""")
                .param("phrase", missing.get(i)).param("model", encoder.modelName())
                .param("vector", Arrays.toString(vectors.get().get(i))).update();
        return true;
    }
}
