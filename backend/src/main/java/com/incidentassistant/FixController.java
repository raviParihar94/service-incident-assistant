package com.incidentassistant;

import com.incidentassistant.Model.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

/** Team fix daalti hai, approver manzoor karta hai. Kaun kya kar sakta hai: SecurityConfig. */
@RestController
@RequestMapping("/api/admin/fixes")
class FixController {
    private final FixService service;

    FixController(FixService service) { this.service = service; }

    @GetMapping List<Fix> all() { return service.all(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) Fix create(@Valid @RequestBody FixRequest r, Principal p) { return service.save(null, r, p.getName()); }
    @PutMapping("/{id}") Fix update(@PathVariable long id, @Valid @RequestBody FixRequest r, Principal p) { return service.save(id, r, p.getName()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id) { service.delete(id); }
    @PostMapping("/{id}/approve") Fix approve(@PathVariable long id, Principal p) { return service.approve(id, p.getName()); }
}

@Service
class FixService {
    private final JdbcClient jdbc;
    private final KnowledgeRepository knowledge;
    private final JsonMapper json;

    FixService(JdbcClient jdbc, KnowledgeRepository knowledge, JsonMapper json) { this.jdbc = jdbc; this.knowledge = knowledge; this.json = json; }

    List<Fix> all() { return knowledge.allFixes(); }

    /** Naya ho ya badla hua, hamesha DRAFT banta hai. */
    @Transactional
    Fix save(Long id, FixRequest r, String user) {
        String problem = TextCleaner.mask(r.problem());
        List<String> phrases = r.phrases() == null ? List.of() : r.phrases().stream().map(TextCleaner::mask).distinct().toList();
        List<String> search = new ArrayList<>(List.of(knowledge.normalize(problem)));
        phrases.forEach(p -> search.add(knowledge.normalize(p)));
        long screen = named("screens", r.screen());
        var params = new java.util.HashMap<String, Object>();
        params.put("c", named("categories", r.type()));
        params.put("s", screen);
        params.put("p", problem);
        params.put("ph", phrases.toArray(String[]::new));
        params.put("se", search.toArray(String[]::new));
        params.put("lc", TextCleaner.mask(r.likelyCause()));
        params.put("ch", TextCleaner.mask(r.checklist()));
        params.put("a", r.audience().name());
        params.put("u", user);
        params.put("id", id);
        long fix = (id == null
            ? jdbc.sql("insert into fixes(category_id, screen_id, problem, phrases, search_phrases, likely_cause, checklist, audience, status, created_by) values (:c, :s, :p, :ph, :se, :lc, :ch, :a, 'DRAFT', :u) returning id")
            : jdbc.sql("update fixes set category_id = :c, screen_id = :s, problem = :p, phrases = :ph, search_phrases = :se, likely_cause = :lc, checklist = :ch, audience = :a, status = 'DRAFT', approved_by = null, approved_at = null, version = version + 1 where id = :id returning id"))
            .params(params).query(Long.class).optional().orElseThrow(FixService::missing);
        jdbc.sql("delete from fix_steps where fix_id = :f").param("f", fix).update();
        jdbc.sql("delete from known_errors where fix_id = :f").param("f", fix).update();
        for (int i = 1; i <= r.steps().size(); i++) {
            StepRequest step = r.steps().get(i - 1);
            var options = List.of(new Option("Yes, solved", "DONE"), new Option("No, still same", i < r.steps().size() ? String.valueOf(i + 1) : "FAIL"));
            jdbc.sql("insert into fix_steps(fix_id, step_no, instruction, question, explanation, options) values (:f, :n, :i, 'Is the problem solved now?', nullif(:e, ''), cast(:o as jsonb))")
                .param("f", fix).param("n", i).param("i", TextCleaner.mask(step.instruction()))
                .param("e", step.explanation() == null ? "" : TextCleaner.mask(step.explanation())).param("o", json.writeValueAsString(options)).update();
        }
        if (r.errorCode() != null && !r.errorCode().isBlank())
            jdbc.sql("insert into known_errors(screen_id, fix_id, error_code) values (:s, :f, :c)").param("s", screen).param("f", fix).param("c", r.errorCode().strip()).update();
        return knowledge.fix(fix).orElseThrow();
    }

    @Transactional
    Fix approve(long id, String user) {
        jdbc.sql("""
                update fixes o set status = 'RETIRED', approved_by = null, approved_at = null from fixes n
                where n.id = :id and o.id <> n.id and o.status = 'APPROVED' and lower(o.problem) = lower(n.problem) and o.screen_id = n.screen_id""")
            .param("id", id).update();
        if (jdbc.sql("update fixes set status = 'APPROVED', approved_by = :u, approved_at = now() where id = :id").param("u", user).param("id", id).update() == 0) throw missing();
        return knowledge.fix(id).orElseThrow();
    }

    void delete(long id) {
        if (jdbc.sql("delete from fixes where id = :id").param("id", id).update() == 0) throw missing();
    }

    /** Table ka naam sirf upar ke code se aata hai, user se nahi. */
    private long named(String table, String name) {
        String clean = TextCleaner.mask(name);
        jdbc.sql("insert into " + table + "(name) values (:n) on conflict do nothing").param("n", clean).update();
        return jdbc.sql("select id from " + table + " where lower(name) = lower(:n)").params(Map.of("n", clean)).query(Long.class).single();
    }

    private static ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }
}
