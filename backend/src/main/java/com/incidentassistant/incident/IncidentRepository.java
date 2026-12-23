package com.incidentassistant.incident;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Purane tickets mein search aur ginti. */
@Repository
public class IncidentRepository {
    private static final String CLOSED = " status in ('Resolved','Closed') ";
    private static final Comparator<PastItem> MOST_USED_FIRST =
        Comparator.comparingInt((PastItem item) -> item.ticketNos().size()).reversed();

    private final JdbcClient jdbc;

    IncidentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public String typeName(long categoryId) {
        return jdbc.sql("select name from categories where id = :id").param("id", categoryId).query(String.class).single();
    }

    public Past past(long categoryId) {
        record Row(String ticketNo, String solution) {}
        List<Row> rows = jdbc.sql("select ticket_no, resolution_notes from tickets where category_id = :id and" + CLOSED + "order by ticket_no")
            .param("id", categoryId).query((rs, i) -> new Row(rs.getString("ticket_no"), rs.getString("resolution_notes"))).list();
        Map<String, List<String>> solutions = new LinkedHashMap<>();
        rows.stream().filter(r -> r.solution() != null && !r.solution().isBlank())
            .forEach(r -> solutions.computeIfAbsent(r.solution().strip(), k -> new ArrayList<>()).add(r.ticketNo()));
        int recorded = solutions.values().stream().mapToInt(List::size).sum();
        List<PastItem> items = solutions.entrySet().stream().map(e -> new PastItem(e.getKey(), e.getValue()))
            .sorted(MOST_USED_FIRST).limit(5).toList();
        return new Past(rows.size(), rows.size() - recorded, items);
    }

    /** Type pata ho to usi type ke tickets, warna sirf wo jo sach mein milte hain. */
    public List<SimilarIncident> similar(String question, Long categoryId) {
        boolean sameType = categoryId != null && past(categoryId).total() > 0;
        return jdbc.sql("""
                select t.*, c.name as type, similarity(t.clean_text, :question) as score
                from tickets t join categories c on c.id = t.category_id
                where t.status in ('Resolved','Closed')
                  and (case when :sameType then t.category_id = :category else similarity(t.clean_text, :question) >= 0.2 end)
                order by score desc, t.ticket_no limit 15""")
            .param("question", question).param("sameType", sameType).param("category", categoryId == null ? -1L : categoryId)
            .query((rs, i) -> new SimilarIncident(rs.getString("ticket_no"), rs.getString("title"), rs.getString("type"),
                rs.getString("status"), rs.getString("created_at"), (int) Math.round(rs.getDouble("score") * 100),
                rs.getString("resolution_notes"))).list();
    }

    /** Ek purana ticket poora. Jo band nahi hua wo chat ki tarah yahan bhi nahi dikhta. */
    Optional<IncidentDetail> closed(String ticketNo) {
        return jdbc.sql("select t.*, c.name as type from tickets t join categories c on c.id = t.category_id where t.ticket_no = :no and t." + CLOSED.strip())
            .param("no", ticketNo).query((rs, i) -> {
                StepsFollowed followed = StepsFollowed.of(rs.getString("steps"), rs.getString("resolution_notes"));
                return new IncidentDetail(rs.getString("ticket_no"), rs.getString("title"), rs.getString("type"), rs.getString("status"),
                    rs.getString("created_at"), rs.getString("resolution_notes"), followed.steps(), followed.written());
            }).optional();
    }

    /** Sabse milte 5 tickets mein se kitne isi type ke hain. */
    public int agreement(String question, long categoryId) {
        return jdbc.sql("select count(*) from (select category_id from tickets where" + CLOSED
                + "order by similarity(clean_text, :question) desc limit 5) closest where category_id = :category")
            .param("question", question).param("category", categoryId).query(Integer.class).single();
    }

    /** Sabse naye mahine ke 15 sabse zyada aane wale incident. Ek type ek hi baar aata hai. */
    List<TopIncident> top() {
        return jdbc.sql("""
                with recent as (select * from tickets where created_at >= (select date_trunc('month', max(created_at)) from tickets))
                select c.name as type, count(*) as n, max(r.created_at)::text as last_seen,
                  mode() within group (order by nullif(trim(r.resolution_notes), '')) as solution,
                  mode() within group (order by r.title) as title,
                  (select min(f.problem) from fixes f where f.category_id = c.id and f.status = 'APPROVED') as problem
                from recent r join categories c on c.id = r.category_id
                group by c.id, c.name order by n desc, last_seen desc, type limit 15""")
            .query((rs, i) -> {
                String problem = rs.getString("problem");
                return new TopIncident(problem == null ? rs.getString("title") : problem, rs.getString("type"), rs.getInt("n"),
                    rs.getString("last_seen"), rs.getString("solution"), problem != null);
            }).list();
    }

    Stats stats() {
        return jdbc.sql("select count(*), count(distinct category_id), min(created_at)::text, max(created_at)::text from tickets")
            .query((rs, i) -> new Stats(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4))).single();
    }

    /** Pichhle 30 din mein sabse zyada poochhi gayi problems, saaf naam ke saath. */
    List<String> commonQuestions() {
        return jdbc.sql("""
                select min(f.problem) from fixes f
                left join (select lower(problem) p, count(*) n from conversations
                  where problem is not null and created_at > now() - interval '30 days' group by 1) a on a.p = lower(f.problem)
                left join (select category_id, count(*) n from tickets group by 1) t on t.category_id = f.category_id
                where f.status = 'APPROVED' and f.audience = 'ALL'
                group by lower(f.problem) order by max(coalesce(a.n, 0)) desc, max(coalesce(t.n, 0)) desc, 1 limit 6""")
            .query(String.class).list();
    }
}
