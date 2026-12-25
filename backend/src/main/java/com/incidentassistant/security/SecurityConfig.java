package com.incidentassistant.security;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/** Demo login. A real system would use single sign-on here. */
@Configuration
class SecurityConfig {
    @ConfigurationProperties("app")
    record AppProperties(Map<String, Account> users) {
        record Account(String password, Role role) {}
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/admin/fixes/*/approve", "/api/admin/fixes/*/retire").hasRole("APPROVER")
                .requestMatchers(HttpMethod.POST, "/api/admin/incidents").hasRole("APPROVER")
                .requestMatchers("/api/admin/**").hasAnyRole("TEAM", "APPROVER")
                .anyRequest().authenticated())
            .csrf(c -> c.spa())
            .formLogin(Customizer.withDefaults())
            .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return PasswordEncoderFactories.createDelegatingPasswordEncoder(); }

    @Bean
    UserDetailsService users(AppProperties props, PasswordEncoder encoder) {
        var manager = new InMemoryUserDetailsManager();
        props.users().forEach((name, account) -> {
            if (account.password() == null || account.password().isBlank())
                throw new IllegalStateException("Password missing for user '" + name + "'. Fill the .env file.");
            manager.createUser(User.withUsername(name).password(encoder.encode(account.password())).roles(account.role().name()).build());
        });
        return manager;
    }
}
