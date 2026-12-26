package com.incidentassistant.quality;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
class AccuracyRepository {
    private final JdbcClient jdbc;
    private final JsonMapper json;

    AccuracyRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    void save(AccuracyReport report, String user) {
        jdbc.sql("insert into accuracy_runs(accuracy, report, run_by) values (:accuracy, cast(:report as "
                        + "jsonb), :user)")
                .param("accuracy", report.accuracy())
                .param("report", json.writeValueAsString(report))
                .param("user", user)
                .update();
    }

    Optional<AccuracyReport> latest() {
        return jdbc.sql("select report from accuracy_runs order by id desc limit 1")
                .query((rs, i) -> json.readValue(rs.getString(1), AccuracyReport.class))
                .optional();
    }

    List<PastRun> history() {
        return jdbc.sql("select accuracy, run_by, created_at from accuracy_runs order by id desc limit 10")
                .query((rs, i) -> new PastRun(
                        rs.getInt("accuracy"),
                        rs.getString("run_by"),
                        rs.getTimestamp("created_at").toInstant().toString()))
                .list();
    }

    /** Compares the last step shown in each chat with its fix. Chats whose fix was edited later are left out. */
    private static final String STEPS_SHOWN = """
        select exists (select 1 from fix_steps s where s.fix_id = c.fix_id and s.instruction =
          m.payload->'step'->>'instruction') as grounded
        from conversations c join fixes f on f.id = c.fix_id and f.version = c.fix_version
        join lateral (select payload from messages where conversation_id = c.id and payload->>'kind' = 'STEP' order
          by id desc limit 1) m on true
        where c.created_at > now() - interval '30 days'""";

    LiveUse live() {
        return jdbc.sql("""
                select count(*) as chats, count(*) filter (where c.state = 'RESOLVED') as solved,
                  count(*) filter (where c.state = 'ESCALATED') as support,
                  count(*) filter (where f.is_correct) as useful, count(*) filter (where not f.is_correct) as
                    not_useful,
                  (select count(*) from (%1$s) x) as steps, (select count(*) from (%1$s) x where grounded) as grounded
                from conversations c
                left join lateral (select is_correct from feedback where conversation_id = c.id order by id desc
                  limit 1) f on true
                where c.problem_text is not null and c.created_at > now() - interval
                  '30 days'""".formatted(STEPS_SHOWN))
                .query((rs, i) -> new LiveUse(
                        rs.getInt("chats"),
                        rs.getInt("solved"),
                        rs.getInt("support"),
                        rs.getInt("useful"),
                        rs.getInt("not_useful"),
                        rs.getInt("steps"),
                        rs.getInt("grounded")))
                .single();
    }
}
