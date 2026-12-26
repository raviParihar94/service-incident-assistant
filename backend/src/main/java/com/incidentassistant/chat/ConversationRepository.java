package com.incidentassistant.chat;

import com.incidentassistant.security.Viewer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
class ConversationRepository {
    private static final String SELECT = "select * from conversations where id = :id and user_ref = :user";

    private final JdbcClient jdbc;
    private final JsonMapper json;

    ConversationRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    UUID create(String user, Long helpScreenId) {
        return jdbc.sql("insert into conversations(user_ref, state, help_screen_id) values (:user, 'NEW', :screen) "
                        + "returning id")
                .param("user", user)
                .param("screen", helpScreenId)
                .query(UUID.class)
                .single();
    }

    Optional<Conversation> find(UUID id, Viewer viewer) {
        return query(SELECT, id, viewer);
    }

    /** Locks the row, so two clicks at the same time run one after the other. */
    Optional<Conversation> findAndLock(UUID id, Viewer viewer) {
        return query(SELECT + " for update", id, viewer);
    }

    void save(Conversation c) {
        Map<String, Object> columns = new HashMap<>();
        columns.put("id", c.id);
        columns.put("state", c.state.name());
        columns.put("text", c.problemText);
        columns.put("problem", c.problem);
        columns.put("code", c.errorCode);
        columns.put("confidence", c.confidence);
        columns.put("category", c.categoryId);
        columns.put("screen", c.screenId);
        columns.put("sure", c.screenSure);
        columns.put("fix", c.fixId);
        columns.put("version", c.fixVersion);
        columns.put("step", c.currentStep);
        columns.put("shown", c.stepsShown);
        columns.put("misses", c.misses);
        columns.put("tried", json.writeValueAsString(c.tried));
        jdbc.sql("""
            update conversations set state = :state, problem_text = :text, problem = :problem, error_code = :code,
              confidence = :confidence,
              category_id = :category, screen_id = :screen, screen_sure = :sure, fix_id = :fix, fix_version = :version,
              current_step = :step, steps_shown = :shown, misses = :misses, tried = cast(:tried as jsonb) where id
                = :id""").params(columns).update();
    }

    void add(UUID id, Message message) {
        add(id, message, null);
    }

    void add(UUID id, Message message, String modelName) {
        jdbc.sql("""
                insert into messages(conversation_id, role, masked_text, payload, model_version)
                values (:id, :role, :text, cast(:payload as jsonb), :model)""")
                .param("id", id)
                .param("role", message.role())
                .param("text", message.text())
                .param("payload", json.writeValueAsString(message))
                .param("model", modelName)
                .update();
    }

    List<Message> messages(UUID id) {
        return jdbc.sql("select payload from messages where conversation_id = :id order by id")
                .param("id", id)
                .query((rs, i) -> json.readValue(rs.getString(1), Message.class))
                .list();
    }

    void saveFeedback(UUID id, boolean useful) {
        jdbc.sql("insert into feedback(conversation_id, is_correct) values (:id, :useful)")
                .param("id", id)
                .param("useful", useful)
                .update();
    }

    /** Without the chats in which nothing was understood yet. */
    List<RecentQuestion> recent(String user) {
        return jdbc.sql("""
                select id, problem_text from (
                  select distinct on (lower(problem_text)) id, problem_text, created_at from conversations
                  where user_ref = :user and problem_text is not null and (problem is not null or state <> 'NEW')
                  order by lower(problem_text), created_at desc) latest
                order by created_at desc limit 5""")
                .param("user", user)
                .query((rs, i) -> new RecentQuestion(rs.getObject(1, UUID.class), rs.getString(2)))
                .list();
    }

    private Optional<Conversation> query(String sql, UUID id, Viewer viewer) {
        return jdbc.sql(sql)
                .param("id", id)
                .param("user", viewer.name())
                .query((rs, i) -> read(rs, viewer))
                .optional();
    }

    private Conversation read(ResultSet rs, Viewer viewer) throws SQLException {
        var c = new Conversation();
        c.id = rs.getObject("id", UUID.class);
        c.viewer = viewer;
        c.state = State.valueOf(rs.getString("state"));
        c.problemText = rs.getString("problem_text");
        c.problem = rs.getString("problem");
        c.errorCode = rs.getString("error_code");
        c.confidence = rs.getString("confidence");
        c.categoryId = rs.getObject("category_id", Long.class);
        c.screenId = rs.getObject("screen_id", Long.class);
        c.helpScreenId = rs.getObject("help_screen_id", Long.class);
        c.fixId = rs.getObject("fix_id", Long.class);
        c.fixVersion = rs.getObject("fix_version", Integer.class);
        c.screenSure = rs.getBoolean("screen_sure");
        c.currentStep = rs.getInt("current_step");
        c.stepsShown = rs.getInt("steps_shown");
        c.misses = rs.getInt("misses");
        c.tried = new ArrayList<>(json.readValue(rs.getString("tried"), new TypeReference<List<String>>() {}));
        return c;
    }
}
