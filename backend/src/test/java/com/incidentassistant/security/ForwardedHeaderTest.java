package com.incidentassistant.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.incidentassistant.ApiTest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Needs a real Tomcat, because Tomcat handles these headers. */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
            "app.users.dealer.password=t1",
            "app.users.team.password=t2",
            "app.users.approver.password=t3",
            "app.ai.enabled=false",
            "spring.flyway.locations=classpath:db/migration,classpath:db/demo"
        })
class ForwardedHeaderTest extends ApiTest {
    @LocalServerPort
    int port;

    /** The same setting decides about X-Forwarded-For. With it a client could get a new address for every password. */
    @Test
    void headersOfAnUnknownProxyAreIgnored() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/"))
                    .header("Accept", "text/html")
                    .header("X-Forwarded-For", "203.0.113.9")
                    .header("X-Forwarded-Proto", "https")
                    .build();
            var response = client.send(request, BodyHandlers.discarding());
            assertThat(response.statusCode()).isEqualTo(302);
            assertThat(response.headers().firstValue("Location"))
                    .hasValueSatisfying(to -> assertThat(to).doesNotStartWith("https"));
        }
    }
}
