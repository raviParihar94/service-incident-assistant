package com.incidentassistant.fix;

import com.incidentassistant.text.TextNormalizer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Stores and reads fixes. */
@Repository
public class FixRepository {
    /** Dealers never get INTERNAL fixes. The SQL needs f = fixes and the :internal parameter. */
    public static final String VISIBLE = " f.status = 'APPROVED' and (f.audience = 'ALL' or :internal) ";

    private static final String SELECT = """
        select f.*, c.name as type, s.name as screen,
               (select k.error_code from known_errors k where k.fix_id = f.id order by k.id limit 1) as error_code
        from fixes f join categories c on c.id = f.category_id join screens s on s.id = f.screen_id\s""";

    private final JdbcClient jdbc;
    private final JsonMapper json;

    FixRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public Optional<Fix> find(long id) {
        return query(SELECT + "where f.id = :id", Map.of("id", id)).stream().findFirst();
    }

    /** Nobody else can change the fix until the transaction ends. */
    Optional<Fix> findAndLock(long id) {
        return query(SELECT + "where f.id = :id for update of f", Map.of("id", id)).stream()
                .findFirst();
    }

    public List<Fix> approvedFor(String problem, boolean internal) {
        return query(
                SELECT + "where" + VISIBLE + "and lower(f.problem) = lower(:problem) order by f.id",
                Map.of("problem", problem, "internal", internal));
    }

    public Optional<Fix> approvedByErrorCode(String text, boolean internal) {
        String flat = TextNormalizer.flat(text);
        return query(
                        SELECT + "where" + VISIBLE
                                + "and exists (select 1 from known_errors k where k.fix_id = f.id) order by f.id",
                        Map.of("internal", internal))
                .stream()
                .filter(f -> flat.contains(TextNormalizer.flat(f.errorCode())))
                .findFirst();
    }

    public Optional<Long> screenId(String code) {
        return jdbc.sql("select id from screens where upper(screen_code) = upper(:code)")
                .param("code", code)
                .query(Long.class)
                .optional();
    }

    List<Fix> findAll() {
        return query(
                SELECT + "order by case f.status when 'DRAFT' then 1 when 'APPROVED' then 2 else 3 end, f.id desc",
                Map.of());
    }

    Fix insert(FixDraft draft, String user) {
        long screenId = idOf("screens", draft.screen());
        long id = jdbc.sql("""
                insert into fixes(category_id, screen_id, problem, phrases, search_phrases, likely_cause,
                  checklist, audience, status, created_by, changed_by)
                values (:category, :screen, :problem, :phrases, :search, :cause, :checklist, :audience, 'DRAFT',
                  :user, :user) returning id""")
                .params(columns(draft, screenId))
                .param("user", user)
                .query(Long.class)
                .single();
        insertDetails(id, screenId, draft);
        return find(id).orElseThrow();
    }

    Fix update(long id, FixDraft draft, String user) {
        long screenId = idOf("screens", draft.screen());
        jdbc.sql("""
                update fixes set category_id = :category, screen_id = :screen, problem = :problem, phrases =
                  :phrases, search_phrases = :search,
                  likely_cause = :cause, checklist = :checklist, audience = :audience, changed_by = :user,
                  version = version + 1 where id = :id""")
                .params(columns(draft, screenId))
                .param("id", id)
                .param("user", user)
                .update();
        jdbc.sql("delete from fix_steps where fix_id = :id").param("id", id).update();
        jdbc.sql("delete from known_errors where fix_id = :id").param("id", id).update();
        insertDetails(id, screenId, draft);
        return find(id).orElseThrow();
    }

    /** Retires the older approved fix for the same problem and screen, so the chat has only one answer. */
    void retireOlder(long id) {
        jdbc.sql("""
                update fixes o set status = 'RETIRED', approved_by = null, approved_at = null from fixes n
                where n.id = :id and o.id <> n.id and o.status = 'APPROVED'
                  and lower(o.problem) = lower(n.problem) and o.screen_id = n.screen_id""").param("id", id).update();
    }

    void retire(long id) {
        jdbc.sql("update fixes set status = 'RETIRED', approved_by = null, approved_at = null where id = :id")
                .param("id", id)
                .update();
    }

    void approve(long id, String user) {
        jdbc.sql("update fixes set status = 'APPROVED', approved_by = :user, approved_at = now() where id = :id")
                .param("user", user)
                .param("id", id)
                .update();
    }

    void delete(long id) {
        jdbc.sql("delete from fixes where id = :id").param("id", id).update();
    }

    private Map<String, Object> columns(FixDraft draft, long screenId) {
        Map<String, Object> columns = new HashMap<>();
        columns.put("category", idOf("categories", draft.type()));
        columns.put("screen", screenId);
        columns.put("problem", draft.problem());
        columns.put("phrases", draft.phrases().toArray(String[]::new));
        columns.put("search", draft.searchPhrases().toArray(String[]::new));
        columns.put("cause", draft.likelyCause());
        columns.put("checklist", draft.checklist());
        columns.put("audience", draft.audience().name());
        return columns;
    }

    private void insertDetails(long fixId, long screenId, FixDraft draft) {
        for (Step step : draft.steps())
            jdbc.sql("""
                    insert into fix_steps(fix_id, step_no, instruction, question, explanation, options)
                    values (:fix, :no, :instruction, :question, :explanation, cast(:options as jsonb))""")
                    .param("fix", fixId)
                    .param("no", step.no())
                    .param("instruction", step.instruction())
                    .param("question", step.question())
                    .param("explanation", step.explanation())
                    .param("options", json.writeValueAsString(step.options()))
                    .update();
        if (draft.errorCode() != null && !draft.errorCode().isBlank())
            jdbc.sql("insert into known_errors(screen_id, fix_id, error_code) values (:screen, :fix, :code)")
                    .param("screen", screenId)
                    .param("fix", fixId)
                    .param("code", draft.errorCode().strip())
                    .update();
    }

    /** Creates the name if it is new. The table name comes only from this class, never from a user. */
    private long idOf(String table, String name) {
        jdbc.sql("insert into " + table + "(name) values (:name) on conflict do nothing")
                .param("name", name)
                .update();
        return jdbc.sql("select id from " + table + " where lower(name) = lower(:name)")
                .param("name", name)
                .query(Long.class)
                .single();
    }

    private List<Fix> query(String sql, Map<String, ?> params) {
        List<Fix> found =
                jdbc.sql(sql).params(params).query((rs, i) -> withoutSteps(rs)).list();
        if (found.isEmpty()) return found;
        Map<Long, Fix> byId = new LinkedHashMap<>();
        found.forEach(f -> byId.put(f.id(), f));
        jdbc.sql("select * from fix_steps where fix_id in (:ids) order by fix_id, step_no")
                .param("ids", byId.keySet())
                .query(rs -> {
                    byId.get(rs.getLong("fix_id")).steps().add(step(rs));
                });
        return found;
    }

    private static Fix withoutSteps(ResultSet rs) throws SQLException {
        return new Fix(
                rs.getLong("id"),
                rs.getString("problem"),
                List.of((String[]) rs.getArray("phrases").getArray()),
                rs.getLong("category_id"),
                rs.getString("type"),
                rs.getLong("screen_id"),
                rs.getString("screen"),
                rs.getString("likely_cause"),
                rs.getString("checklist"),
                rs.getString("error_code"),
                FixStatus.valueOf(rs.getString("status")),
                Audience.valueOf(rs.getString("audience")),
                rs.getString("created_by"),
                rs.getString("changed_by"),
                rs.getString("approved_by"),
                rs.getInt("version"),
                new ArrayList<>());
    }

    private Step step(ResultSet rs) throws SQLException {
        return new Step(
                rs.getInt("step_no"),
                rs.getString("instruction"),
                rs.getString("question"),
                rs.getString("explanation"),
                json.readValue(rs.getString("options"), new TypeReference<List<Option>>() {}));
    }
}
