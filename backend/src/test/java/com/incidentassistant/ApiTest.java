package com.incidentassistant;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Tests the API from the outside with a real PostgreSQL. */
@SpringBootTest(
        properties = {
            "app.users.dealer.password=t1",
            "app.users.team.password=t2",
            "app.users.approver.password=t3",
            "app.ai.enabled=false",
            "spring.flyway.locations=classpath:db/migration,classpath:db/demo"
        })
@AutoConfigureMockMvc
public abstract class ApiTest {
    @ServiceConnection
    static final PostgreSQLContainer DB = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg17").asCompatibleSubstituteFor("postgres"));

    static {
        DB.start();
    }

    protected record Reply(int status, JsonNode body) {
        public JsonNode last() {
            return body.get("messages").get(body.get("messages").size() - 1);
        }

        public JsonNode message(String kind) {
            JsonNode found = null;
            for (JsonNode m : body.get("messages"))
                if (kind.equals(m.path("kind").asString())) found = m;
            return found;
        }

        public String id() {
            return body.get("id").asString();
        }

        public String action(String label) {
            for (JsonNode b : last().get("buttons"))
                if (label.equals(b.get("label").asString()))
                    return b.get("action").asString();
            throw new AssertionError("No button " + label + " in " + last());
        }
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcClient jdbc;

    @Autowired
    protected JsonMapper json;

    protected Reply call(String who, HttpMethod method, String url, Object body) {
        return call(who, method, url, null, body);
    }

    /** urlValue: fills the {..} in the url, correctly encoded. */
    protected Reply call(String who, HttpMethod method, String url, String urlValue, Object body) {
        try {
            var r = (urlValue == null ? request(method, url) : request(method, url, urlValue))
                    .with(user(who).roles(who.split("-")[0].toUpperCase()))
                    .with(csrf());
            if (body != null) r.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
            var res = mvc.perform(r).andReturn().getResponse();
            String text = res.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
            return new Reply(
                    res.getStatus(), text.startsWith("{") || text.startsWith("[") ? json.readTree(text) : null);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    protected Reply upload(String who, String url, byte[] file) {
        try {
            var r = multipart(url)
                    .file(new MockMultipartFile("file", "incidents.xlsx", null, file))
                    .with(user(who).roles(who.toUpperCase()))
                    .with(csrf());
            var res = mvc.perform(r).andReturn().getResponse();
            String text = res.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
            return new Reply(res.getStatus(), text.startsWith("{") ? json.readTree(text) : null);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    protected Reply open(String who) {
        return call(who, HttpMethod.POST, "/api/conversations", Map.of());
    }

    protected Reply say(String who, Reply chat, String text) {
        return call(who, HttpMethod.POST, "/api/conversations/" + chat.id() + "/messages", Map.of("text", text));
    }

    protected Reply press(String who, Reply chat, String label) {
        return call(
                who,
                HttpMethod.POST,
                "/api/conversations/" + chat.id() + "/messages",
                Map.of("action", chat.action(label)));
    }

    protected Reply ask(String who, String text) {
        return say(who, open(who), text);
    }
}
