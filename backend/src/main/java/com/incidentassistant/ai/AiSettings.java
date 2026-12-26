package com.incidentassistant.ai;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.ai")
record AiSettings(
        boolean enabled,
        boolean simpleWords,
        String url,
        String embedModel,
        String chatModel,
        @DefaultValue("30s") Duration retryAfter) {}
