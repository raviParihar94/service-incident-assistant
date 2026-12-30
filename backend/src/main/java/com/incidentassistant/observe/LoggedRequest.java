package com.incidentassistant.observe;

import com.incidentassistant.ai.AiCall;
import java.util.List;
import java.util.UUID;

/** error: empty when the request succeeded. */
record LoggedRequest(
        long id,
        String at,
        UUID conversationId,
        String user,
        String input,
        String question,
        String answer,
        Answered.Details details,
        int durationMs,
        String error,
        int inputTokens,
        int outputTokens,
        List<AiCall> aiCalls) {}
