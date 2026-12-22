package com.incidentassistant;

import com.incidentassistant.Model.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Fixes aur purane tickets mein search. Dealer ko INTERNAL fix kabhi nahi milta. */
@Repository
class KnowledgeRepository {
    private static final String VISIBLE = " f.status = 'APPROVED' and (f.audience = 'ALL' or :internal) ";
    private static final String FIX = """
        select f.*, c.name as type, s.name as screen,
               (select k.error_code from known_errors k where k.fix_id = f.id order by k.id limit 1) as error_code
        from fixes f join categories c on c.id = f.category_id join screens s on s.id = f.screen_id\s""";
    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final LocalAi ai;

    KnowledgeRepository(JdbcClient jdbc, JsonMapper json, LocalAi ai) { this.jdbc = jdbc; this.json = json; this.ai = ai; }

    Map<String, String> glossary() {
        Map<String, String> words = new LinkedHashMap<>();
        jdbc.sql("select word, meaning from glossary").query(rs -> { words.put(rs.getString(1), rs.getString(2)); });
        return words;
    }

    String normalize(String text) { return TextCleaner.normalize(text, glossary()); }

    double similarity(String a, String b) {
        return jdbc.sql("select similarity(:a, :b)").param("a", a).param("b", b).query(Double.class).single();
    }

    List<Candidate> rank(String query, boolean internal) {
        return jdbc.sql("select min(f.problem) as problem, max(similarity(p, :q)) as score from fixes f cross join lateral unnest(f.search_phrases) p where"
                + VISIBLE + "group by lower(f.problem) order by score desc, problem")
            .param("q", query).param("internal", internal)
            .query((rs, i) -> new Candidate(rs.getString("problem"), rs.getDouble("score"))).list();
    }

    /** Shabd alag par matlab ek jaisa. AI band ho to khaali list. */
    List<Candidate> byMeaning(String query, boolean internal) {
        if (!ai.enabled() || !fillPhraseVectors()) return List.of();
        return ai.question(query).map(v -> jdbc.sql("select min(f.problem) as problem, max(1 - (v.embedding <=> cast(:q as vector))) as score from fixes f cross join lateral unnest(f.search_phrases) p join phrase_vectors v on v.phrase = p and v.model = :m where"
                + VISIBLE + "group by lower(f.problem) order by score desc, problem")
            .param("q", Arrays.toString(v)).param("m", ai.embedModel()).param("internal", internal)
            .query((rs, i) -> new Candidate(rs.getString("problem"), rs.getDouble("score"))).list()).orElse(List.of());
    }

    /** Naye approved vaakyon ke numbers banata hai; pehle se bane hon to kuch nahi karta. */
    boolean fillPhraseVectors() {
        List<String> missing = jdbc.sql("select distinct p from fixes f cross join lateral unnest(f.search_phrases) p where f.status = 'APPROVED' and not exists (select 1 from phrase_vectors v where v.phrase = p and v.model = :m) limit 200")
            .param("m", ai.embedModel()).query(String.class).list();
        if (missing.isEmpty()) return true;
        var vectors = ai.phrases(missing);
        if (vectors.isEmpty()) return false;
        for (int i = 0; i < missing.size(); i++)
            jdbc.sql("insert into phrase_vectors(phrase, model, embedding) values (:p, :m, cast(:v as vector)) on conflict do nothing")
                .param("p", missing.get(i)).param("m", ai.embedModel()).param("v", Arrays.toString(vectors.get().get(i))).update();
        return true;
    }

    List<Fix> approvedFor(String problem, boolean internal) {
        return fixes(FIX + "where" + VISIBLE + "and lower(f.problem) = lower(:p) order by f.id", Map.of("p", problem, "internal", internal));
    }

    Optional<Fix> byErrorCode(String text, boolean internal) {
        String flat = TextCleaner.flat(text);
        return fixes(FIX + "where" + VISIBLE + "and exists (select 1 from known_errors k where k.fix_id = f.id) order by f.id", Map.of("internal", internal))
            .stream().filter(f -> flat.contains(TextCleaner.flat(f.errorCode()))).findFirst();
    }

    Optional<Fix> fix(long id) { return fixes(FIX + "where f.id = :id", Map.of("id", id)).stream().findFirst(); }

    List<Fix> allFixes() { return fixes(FIX + "order by f.status desc, f.id desc", Map.of()); }

    private List<Fix> fixes(String sql, Map<String, ?> params) {
        List<Fix> found = jdbc.sql(sql).params(params).query((rs, i) -> new Fix(rs.getLong("id"), rs.getString("problem"),
            List.of((String[]) rs.getArray("phrases").getArray()), rs.getLong("category_id"), rs.getString("type"), rs.getLong("screen_id"),
            rs.getString("screen"), rs.getString("likely_cause"), rs.getString("checklist"), rs.getString("error_code"), rs.getString("status"),
            Audience.valueOf(rs.getString("audience")), rs.getString("created_by"), rs.getString("approved_by"), rs.getInt("version"), new ArrayList<>())).list();
        if (found.isEmpty()) return found;
        Map<Long, Fix> byId = new LinkedHashMap<>();
        found.forEach(f -> byId.put(f.id(), f));
        jdbc.sql("select * from fix_steps where fix_id in (:ids) order by fix_id, step_no").param("ids", byId.keySet())
            .query(rs -> { byId.get(rs.getLong("fix_id")).steps().add(new Step(rs.getInt("step_no"), rs.getString("instruction"), rs.getString("question"),
                rs.getString("explanation"), json.readValue(rs.getString("options"), new TypeReference<List<Option>>() {}))); });
        return found;
    }

    Optional<Long> screenId(String code) {
        return jdbc.sql("select id from screens where upper(screen_code) = upper(:c)").param("c", code).query(Long.class).optional();
    }

    Past past(long categoryId) {
        Map<String, List<String>> solutions = new LinkedHashMap<>();
        int[] count = new int[2];
        jdbc.sql("select ticket_no, resolution_notes from tickets where category_id = :c and status in ('Resolved','Closed') order by ticket_no").param("c", categoryId)
            .query(rs -> {
                count[0]++;
                String notes = rs.getString(2);
                if (notes == null || notes.isBlank()) count[1]++;
                else solutions.computeIfAbsent(notes.strip(), k -> new ArrayList<>()).add(rs.getString(1));
            });
        List<PastItem> items = solutions.entrySet().stream().map(e -> new PastItem(e.getKey(), e.getValue()))
            .sorted((a, b) -> b.ticketNos().size() - a.ticketNos().size()).limit(5).toList();
        return new Past(count[0], count[1], items);
    }

    /** Type pata ho to usi type ke tickets, warna sirf wo jo sach mein milte hain. */
    List<Match> similar(String query, Long categoryId) {
        boolean sameType = categoryId != null && past(categoryId).total() > 0;
        return jdbc.sql("""
                select t.*, c.name as type, similarity(t.clean_text, :q) as score from tickets t join categories c on c.id = t.category_id
                where t.status in ('Resolved','Closed') and (case when :same then t.category_id = :c else similarity(t.clean_text, :q) >= 0.2 end)
                order by score desc, t.ticket_no limit 4""")
            .param("q", query).param("same", sameType).param("c", categoryId == null ? -1L : categoryId)
            .query((rs, i) -> new Match(rs.getString("ticket_no"), rs.getString("title"), rs.getString("type"), rs.getString("status"),
                rs.getString("created_at"), (int) Math.round(rs.getDouble("score") * 100), rs.getString("resolution_notes"))).list();
    }

    /** Sabse milte 5 tickets mein se kitne isi type ke hain. */
    int agreement(String query, long categoryId) {
        return jdbc.sql("select count(*) from (select category_id from tickets where status in ('Resolved','Closed') order by similarity(clean_text, :q) desc limit 5) x where category_id = :c")
            .param("q", query).param("c", categoryId).query(Integer.class).single();
    }

    /** Sabse naye mahine ke 15 sabse zyada aane wale incident. Ek type ek hi baar aata hai. */
    List<TopIncident> top(boolean internal) {
        return jdbc.sql("""
                with recent as (select * from tickets where created_at >= (select date_trunc('month', max(created_at)) from tickets))
                select c.name as type, count(*) as n, max(r.created_at)::text as last_seen,
                  mode() within group (order by nullif(trim(r.resolution_notes), '')) as solution,
                  mode() within group (order by r.title) as title,
                  (select min(f.problem) from fixes f where f.category_id = c.id and""" + VISIBLE + """
                  ) as problem
                from recent r join categories c on c.id = r.category_id group by c.id, c.name order by n desc, last_seen desc, type limit 15""")
            .param("internal", internal).query((rs, i) -> new TopIncident(rs.getString("problem") == null ? rs.getString("title") : rs.getString("problem"),
                rs.getString("type"), rs.getInt("n"), rs.getString("last_seen"), rs.getString("solution"), rs.getString("problem") != null)).list();
    }

    String typeName(long categoryId) { return jdbc.sql("select name from categories where id = :c").param("c", categoryId).query(String.class).single(); }

    Stats stats() {
        return jdbc.sql("select count(*), count(distinct category_id), min(created_at)::text, max(created_at)::text from tickets")
            .query((rs, i) -> new Stats(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4))).single();
    }

    List<String> common() {
        return jdbc.sql("""
                select min(f.problem) from fixes f
                left join (select lower(problem) p, count(*) n from conversations where problem is not null and created_at > now() - interval '30 days' group by 1) a on a.p = lower(f.problem)
                left join (select category_id, count(*) n from tickets group by 1) t on t.category_id = f.category_id
                where f.status = 'APPROVED' and f.audience = 'ALL'
                group by lower(f.problem) order by max(coalesce(a.n, 0)) desc, max(coalesce(t.n, 0)) desc, 1 limit 4""")
            .query(String.class).list();
    }
}
