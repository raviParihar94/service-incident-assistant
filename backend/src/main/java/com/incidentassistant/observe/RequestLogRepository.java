package com.incidentassistant.observe;

import com.incidentassistant.ai.AiCall;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Repository
class RequestLogRepository {
    private static final int PAGE = 50;

    private final JdbcClient jdbc;
    private final JsonMapper json;

    RequestLogRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Transactional
    public void save(Asked asked, Answered answered, List<AiCall> calls, int durationMs) {
        long id = jdbc.sql("""
                insert into request_log(conversation_id, user_ref, input, question, answer, details, duration_ms)
                values (:conversation, :user, :input, :question, :answer, cast(:details as jsonb), :duration)
                returning id""")
                .param("conversation", answered.conversationId())
                .param("user", asked.user())
                .param("input", asked.input().name())
                .param("question", answered.question())
                .param("answer", answered.text())
                .param("details", json.writeValueAsString(answered.details()))
                .param("duration", durationMs)
                .query(Long.class)
                .single();
        calls.forEach(call -> insert(call, id));
    }

    /** Without the conversation, because it may belong to another user. */
    @Transactional
    public void saveFailure(Asked asked, String error, List<AiCall> calls, int durationMs) {
        long id = jdbc.sql("""
                insert into request_log(user_ref, input, question, duration_ms, error)
                values (:user, :input, :question, :duration, :error) returning id""")
                .param("user", asked.user())
                .param("input", asked.input().name())
                .param("question", asked.question())
                .param("duration", durationMs)
                .param("error", error)
                .query(Long.class)
                .single();
        calls.forEach(call -> insert(call, id));
    }

    void saveBackgroundCall(AiCall call) {
        insert(call, null);
    }

    List<LoggedRequest> before(long id) {
        List<LoggedRequest> found = jdbc.sql("select * from request_log where id < :id order by id desc limit " + PAGE)
                .param("id", id)
                .query((rs, i) -> request(rs))
                .list();
        if (found.isEmpty()) return found;
        Map<Long, List<AiCall>> calls =
                callsOf(found.stream().map(LoggedRequest::id).toList());
        return found.stream()
                .map(r -> withCalls(r, calls.getOrDefault(r.id(), List.of())))
                .toList();
    }

    RequestSummary summary() {
        return jdbc.sql("""
                with r as (select * from request_log where at > now() - interval '7 days'),
                  c as (select * from ai_calls where at > now() - interval '7 days')
                select count(*) as requests, count(error) as failed,
                  count(*) filter (where details->>'state' = 'NEW') as not_understood,
                  coalesce(avg(duration_ms), 0)::int as average_ms,
                  coalesce(percentile_cont(0.95) within group (order by duration_ms), 0)::int as slow_ms,
                  (select coalesce(sum(input_tokens), 0) from c where request_id is not null) as input_tokens,
                  (select coalesce(sum(output_tokens), 0) from c where request_id is not null) as output_tokens,
                  (select coalesce(sum(input_tokens), 0) from c where request_id is null) as background_tokens,
                  (select count(*) from c where not ok) as failed_ai_calls
                from r""")
                .query((rs, i) -> new RequestSummary(
                        rs.getInt("requests"),
                        rs.getInt("failed"),
                        rs.getInt("not_understood"),
                        rs.getInt("average_ms"),
                        rs.getInt("slow_ms"),
                        rs.getLong("input_tokens"),
                        rs.getLong("output_tokens"),
                        rs.getLong("background_tokens"),
                        rs.getInt("failed_ai_calls")))
                .single();
    }

    private void insert(AiCall call, Long requestId) {
        jdbc.sql("""
                insert into ai_calls(request_id, purpose, model, input_tokens, output_tokens, duration_ms, ok,
                  remembered)
                values (:request, :purpose, :model, :input, :output, :duration, :ok, :remembered)""")
                .param("request", requestId)
                .param("purpose", call.purpose().name())
                .param("model", call.model())
                .param("input", call.inputTokens())
                .param("output", call.outputTokens())
                .param("duration", call.durationMs())
                .param("ok", call.ok())
                .param("remembered", call.remembered())
                .update();
    }

    private Map<Long, List<AiCall>> callsOf(List<Long> requests) {
        record Found(long request, AiCall call) {}
        return jdbc
                .sql("select * from ai_calls where request_id in (:ids) order by id")
                .param("ids", requests)
                .query((rs, i) -> new Found(rs.getLong("request_id"), call(rs)))
                .list()
                .stream()
                .collect(Collectors.groupingBy(Found::request, Collectors.mapping(Found::call, Collectors.toList())));
    }

    private static AiCall call(ResultSet rs) throws SQLException {
        return new AiCall(
                AiCall.Purpose.valueOf(rs.getString("purpose")),
                rs.getString("model"),
                rs.getInt("input_tokens"),
                rs.getInt("output_tokens"),
                rs.getInt("duration_ms"),
                rs.getBoolean("ok"),
                rs.getBoolean("remembered"));
    }

    private LoggedRequest request(ResultSet rs) throws SQLException {
        String details = rs.getString("details");
        return new LoggedRequest(
                rs.getLong("id"),
                rs.getTimestamp("at").toInstant().toString(),
                rs.getObject("conversation_id", UUID.class),
                rs.getString("user_ref"),
                rs.getString("input"),
                rs.getString("question"),
                rs.getString("answer"),
                details == null ? null : json.readValue(details, Answered.Details.class),
                rs.getInt("duration_ms"),
                rs.getString("error"),
                0,
                0,
                List.of());
    }

    private static LoggedRequest withCalls(LoggedRequest r, List<AiCall> calls) {
        return new LoggedRequest(
                r.id(),
                r.at(),
                r.conversationId(),
                r.user(),
                r.input(),
                r.question(),
                r.answer(),
                r.details(),
                r.durationMs(),
                r.error(),
                calls.stream().mapToInt(AiCall::inputTokens).sum(),
                calls.stream().mapToInt(AiCall::outputTokens).sum(),
                calls);
    }
}
