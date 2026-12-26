package com.incidentassistant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/** Refuses a login after too many wrong passwords, before the password is looked at. */
class LoginLimitFilter extends OncePerRequestFilter {
    /** The login page of Spring Security has only one fixed error text, so this is a page of its own. */
    private static final String PAGE = """
        <!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><meta name="viewport"
          content="width=device-width"><title>Please wait</title></head>
        <body style="font-family: sans-serif; max-width: 22rem; margin: 3rem auto; padding: 0 1rem">
        <h1>Please wait</h1><p>Too many wrong passwords. Please wait %d minutes.</p><p><a href="/login">Back to the
          login</a></p></body></html>
        """.formatted(LoginAttempts.WAIT.toMinutes());

    private static final RequestMatcher LOGIN =
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/login");

    private final LoginAttempts attempts;

    LoginLimitFilter(LoginAttempts attempts) {
        this.attempts = attempts;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !LOGIN.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String name = request.getParameter(UsernamePasswordAuthenticationFilter.SPRING_SECURITY_FORM_USERNAME_KEY);
        if (attempts.allow(name, request.getRemoteAddr())) chain.doFilter(request, response);
        else refuse(response);
    }

    private static void refuse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(LoginAttempts.WAIT.toSeconds()));
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(PAGE);
    }
}
