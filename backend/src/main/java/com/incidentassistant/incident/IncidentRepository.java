package com.incidentassistant.incident;

import com.incidentassistant.rules.Rules;
import com.incidentassistant.text.SolutionNote;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Searches and counts past tickets. */
@Repository
public class IncidentRepository {
    /** Counted back from the newest ticket and not from today, because files are uploaded only now and then. */
    private static final int TOP_DAYS = 30;

    /**
     * Half the title, half the whole incident. The title alone put the right incident first less often. The whole
     * incident alone lost more in the top 5. See part 0 of docs/evaluation.md.
     */
    private static final String BY_MEANING = """
        1 - ((v.embedding <=> cast(:vector as vector))
          + coalesce(w.embedding <=> cast(:vector as vector), v.embedding <=> cast(:vector as vector))) / 2""";

    /**
     * Incidents below this are not shown. With 0.4, the right one was hidden for 5 of 101 questions, although it was
     * among the first five.
     */
    private static final double WORTH_SHOWING = Rules.get().search().limits().incidentShown();

    private static final String CLOSED = " status in ('Resolved','Closed') ";
    private static final Comparator<PastItem> MOST_USED_FIRST =
            Comparator.comparingInt((PastItem item) -> item.ticketNos().size()).reversed();

    private final JdbcClient jdbc;

    IncidentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public String typeName(long categoryId) {
        return jdbc.sql("select name from categories where id = :id")
                .param("id", categoryId)
                .query(String.class)
                .single();
    }

    public Past past(long categoryId) {
        record Row(String ticketNo, String solution) {}
        List<Row> rows = jdbc.sql("select ticket_no, resolution_notes from tickets where category_id = :id and" + CLOSED
                        + "order by ticket_no")
                .param("id", categoryId)
                .query((rs, i) ->
                        new Row(rs.getString("ticket_no"), SolutionNote.usefulOrNull(rs.getString("resolution_notes"))))
                .list();
        Map<String, List<String>> solutions = new LinkedHashMap<>();
        rows.stream()
                .filter(r -> r.solution() != null)
                .forEach(r -> solutions
                        .computeIfAbsent(r.solution(), k -> new ArrayList<>())
                        .add(r.ticketNo()));
        int recorded = solutions.values().stream().mapToInt(List::size).sum();
        List<PastItem> items = solutions.entrySet().stream()
                .map(e -> new PastItem(e.getKey(), e.getValue()))
                .sorted(MOST_USED_FIRST)
                .limit(5)
                .toList();
        return new Past(rows.size(), rows.size() - recorded, items);
    }

    /** Tickets of the same type when the type is known, otherwise only those that really match. */
    public List<SimilarIncident> similarByWords(String question, Long categoryId) {
        return similar("similarity(t.clean_text, :question)", "", 0.2, categoryId, Map.of("question", question));
    }

    /** Needs the meaning of the tickets in phrase_vectors. Tickets that are not encoded yet are missing. */
    public List<SimilarIncident> similarByMeaning(String vector, String model, Long categoryId) {
        return similar(
                BY_MEANING,
                "join phrase_vectors v on v.phrase = t.clean_text and v.model = :model"
                        + " left join phrase_vectors w on w.phrase = t.full_text and w.model = :model",
                WORTH_SHOWING,
                categoryId,
                Map.of("vector", vector, "model", model));
    }

    private List<SimilarIncident> similar(
            String score, String join, double atLeast, Long categoryId, Map<String, ?> params) {
        boolean sameType = categoryId != null && past(categoryId).total() > 0;
        return jdbc.sql("""
                select * from (
                  select t.*, c.name as type, %s as score from tickets t join categories c on c.id = t.category_id %s
                  where t.status in ('Resolved','Closed') and (not :sameType or t.category_id = :category)) s
                where :sameType or score >= :atLeast
                order by score desc, ticket_no limit 15""".formatted(score, join))
                .params(params)
                .param("atLeast", atLeast)
                .param("sameType", sameType)
                .param("category", categoryId == null ? -1L : categoryId)
                .query((rs, i) -> new SimilarIncident(
                        rs.getString("ticket_no"),
                        rs.getString("title"),
                        rs.getString("type"),
                        rs.getString("status"),
                        rs.getString("created_at"),
                        (int) Math.round(rs.getDouble("score") * 100),
                        SolutionNote.usefulOrNull(rs.getString("resolution_notes"))))
                .list();
    }

    /** One past ticket in full. Open tickets are not shown, the same as in the chat. */
    Optional<IncidentDetail> closed(String ticketNo) {
        return jdbc.sql("select t.*, c.name as type from tickets t join categories c on c.id = t.category_id where "
                        + "t.ticket_no = :no and t."
                        + CLOSED.strip())
                .param("no", ticketNo)
                .query((rs, i) -> {
                    String solution = SolutionNote.usefulOrNull(rs.getString("resolution_notes"));
                    StepsFollowed followed = StepsFollowed.of(rs.getString("steps"), solution);
                    return new IncidentDetail(
                            rs.getString("ticket_no"),
                            rs.getString("title"),
                            rs.getString("type"),
                            rs.getString("status"),
                            rs.getString("created_at"),
                            solution,
                            followed.steps(),
                            followed.written());
                })
                .optional();
    }

    /** How many of the 5 closest tickets are of this type. */
    public int agreement(String question, long categoryId) {
        return jdbc.sql("select count(*) from (select category_id from tickets where" + CLOSED
                        + "order by similarity(clean_text, :question) desc limit 5) closest where category_id = "
                        + ":category")
                .param("question", question)
                .param("category", categoryId)
                .query(Integer.class)
                .single();
    }

    /** The 15 most frequent incidents of the last days in the data. Each type appears once. */
    List<TopIncident> top() {
        return jdbc.sql("""
                with recent as (select * from tickets where created_at > (select max(created_at) - :days from tickets))
                select c.name as type, count(*) as n, max(r.created_at)::text as last_seen,
                  array(select trim(x.resolution_notes) from recent x where x.category_id = c.id and
                    x.resolution_notes is not null
                    group by 1 order by count(*) desc, 1) as solutions,
                  mode() within group (order by r.title) as title,
                  (select min(f.problem) from fixes f where f.category_id = c.id and f.status = 'APPROVED') as problem
                from recent r join categories c on c.id = r.category_id
                group by c.id, c.name order by n desc, last_seen desc, type limit 15""")
                .param("days", TOP_DAYS)
                .query((rs, i) -> {
                    String problem = rs.getString("problem");
                    String solution = Arrays.stream(
                                    (String[]) rs.getArray("solutions").getArray())
                            .filter(SolutionNote::saysHow)
                            .findFirst()
                            .orElse(null);
                    return new TopIncident(
                            problem == null ? rs.getString("title") : problem,
                            rs.getString("type"),
                            rs.getInt("n"),
                            rs.getString("last_seen"),
                            solution,
                            problem != null);
                })
                .list();
    }

    Stats stats() {
        return jdbc.sql("""
                select count(*), count(distinct category_id), min(created_at)::text, max(created_at)::text,
                  greatest(min(created_at), max(created_at) - :days + 1)::text from tickets""")
                .param("days", TOP_DAYS)
                .query((rs, i) ->
                        new Stats(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5)))
                .single();
    }

    /** The most asked problems of the last 30 days, by their clean names. */
    List<String> commonQuestions() {
        return jdbc.sql("""
                select min(f.problem) from fixes f
                left join (select lower(problem) p, count(*) n from conversations
                  where problem is not null and created_at > now() - interval '30 days' group by 1) a on a.p =
                    lower(f.problem)
                left join (select category_id, count(*) n from tickets group by 1) t on t.category_id = f.category_id
                where f.status = 'APPROVED' and f.audience = 'ALL'
                group by lower(f.problem) order by max(coalesce(a.n, 0)) desc, max(coalesce(t.n, 0)) desc, 1 limit
                  6""").query(String.class).list();
    }
}
