package com.incidentassistant.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.incidentassistant.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MvcResult;

/** Every test uses its own computer address, because the app counts wrong passwords by name and address. */
class LoginApiTest extends ApiTest {
    private static final String IN = "302 /";
    private static final String WRONG = "302 /login?error";
    private static final String LOCKED = "429 null";

    private MvcResult login(String address, String name, String password) {
        try {
            return mvc.perform(post("/login")
                            .param("username", name)
                            .param("password", password)
                            .with(csrf())
                            .with((MockHttpServletRequest r) -> {
                                r.setRemoteAddr(address);
                                return r;
                            }))
                    .andReturn();
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private String result(String address, String name, String password) {
        var response = login(address, name, password).getResponse();
        return response.getStatus() + " " + response.getRedirectedUrl();
    }

    private void wrong(int times, String address, String name) {
        for (int i = 0; i < times; i++)
            assertThat(result(address, name, "wrong" + i)).isEqualTo(WRONG);
    }

    @Test
    void afterFiveWrongPasswordsEvenTheRightOneIsRefused() {
        wrong(5, "10.0.0.1", "dealer");
        assertThat(result("10.0.0.1", "dealer", "t1")).isEqualTo(LOCKED);
    }

    @Test
    void fourWrongPasswordsAreFineAndTheRightOneStartsTheCountAgain() {
        for (int round = 0; round < 3; round++) {
            wrong(4, "10.0.0.2", "dealer");
            assertThat(result("10.0.0.2", "dealer", "t1")).isEqualTo(IN);
        }
    }

    @Test
    void nobodyCanLockAUserOutOnAnotherComputer() {
        wrong(5, "10.0.0.3", "approver");
        assertThat(result("10.0.0.3", "approver", "t3")).isEqualTo(LOCKED);
        assertThat(result("10.0.0.4", "approver", "t3")).isEqualTo(IN);
        assertThat(result("10.0.0.3", "team", "t2")).isEqualTo(IN);
    }

    @Test
    void anotherWayToWriteTheNameDoesNotHelp() {
        wrong(2, "10.0.0.5", "team");
        wrong(2, "10.0.0.5", "TEAM");
        wrong(1, "10.0.0.5", " Team ");
        assertThat(result("10.0.0.5", "team", "t2")).isEqualTo(LOCKED);
    }

    @Test
    void theMessageDoesNotTellWhichNamesExist() throws Exception {
        wrong(5, "10.0.0.6", "dealer");
        wrong(5, "10.0.0.6", "nobody");
        String known = login("10.0.0.6", "dealer", "x").getResponse().getContentAsString();
        assertThat(known).contains("Too many wrong passwords. Please wait 15 minutes.");
        assertThat(login("10.0.0.6", "nobody", "x").getResponse().getContentAsString())
                .isEqualTo(known);
    }
}
