package com.incidentassistant;

import com.incidentassistant.Model.*;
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
    /** Ek baatcheet ki abhi ki haalat. */
    static final class Conversation {
        UUID id;
        State state = State.NEW;
        String problemText, problem, errorCode, confidence;
        Long categoryId, screenId, helpScreenId, fixId;
        Integer fixVersion;
        boolean screenSure = true;
        int currentStep, stepsShown, misses;
        List<String> tried = new ArrayList<>();
    }

    private final JdbcClient jdbc;
    private final JsonMapper json;

    ConversationRepository(JdbcClient jdbc, JsonMapper json) { this.jdbc = jdbc; this.json = json; }

    UUID create(String user, Long helpScreenId) {
        return jdbc.sql("insert into conversations(user_ref, state, help_screen_id) values (:u, 'NEW', :s) returning id")
            .param("u", user).param("s", helpScreenId).query(UUID.class).single();
    }

    /** lock: do click ek saath aayein to ek ke baad ek chalein. */
    Optional<Conversation> find(UUID id, String user, boolean lock) {
        return jdbc.sql("select * from conversations where id = :id and user_ref = :u" + (lock ? " for update" : "")).param("id", id).param("u", user)
            .query((rs, i) -> {
                var c = new Conversation();
                c.id = id;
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
            }).optional();
    }

    void save(Conversation c) {
        Map<String, Object> p = new HashMap<>();
        p.put("id", c.id); p.put("state", c.state.name()); p.put("text", c.problemText); p.put("problem", c.problem); p.put("code", c.errorCode);
        p.put("conf", c.confidence); p.put("cat", c.categoryId); p.put("screen", c.screenId); p.put("sure", c.screenSure); p.put("fix", c.fixId);
        p.put("ver", c.fixVersion); p.put("step", c.currentStep); p.put("shown", c.stepsShown); p.put("misses", c.misses); p.put("tried", json.writeValueAsString(c.tried));
        jdbc.sql("""
            update conversations set state = :state, problem_text = :text, problem = :problem, error_code = :code, confidence = :conf, category_id = :cat,
              screen_id = :screen, screen_sure = :sure, fix_id = :fix, fix_version = :ver, current_step = :step, steps_shown = :shown, misses = :misses,
              tried = cast(:tried as jsonb) where id = :id""").params(p).update();
    }

    void add(UUID id, Message m) { add(id, m, null); }

    void add(UUID id, Message m, String model) {
        jdbc.sql("insert into messages(conversation_id, role, masked_text, payload, model_version) values (:c, :r, :t, cast(:p as jsonb), :m)")
            .param("c", id).param("r", m.role()).param("t", m.text()).param("p", json.writeValueAsString(m)).param("m", model).update();
    }

    List<Message> messages(UUID id) {
        return jdbc.sql("select payload from messages where conversation_id = :c order by id").param("c", id)
            .query((rs, i) -> json.readValue(rs.getString(1), Message.class)).list();
    }

    void feedback(UUID id, boolean correct) {
        jdbc.sql("insert into feedback(conversation_id, is_correct) values (:c, :ok)").param("c", id).param("ok", correct).update();
    }

    List<Recent> recent(String user) {
        return jdbc.sql("""
                select id, problem_text from (select distinct on (lower(problem_text)) id, problem_text, created_at from conversations
                  where user_ref = :u and problem is not null order by lower(problem_text), created_at desc) x order by created_at desc limit 5""")
            .param("u", user).query((rs, i) -> new Recent(rs.getObject(1, UUID.class), rs.getString(2))).list();
    }
}
