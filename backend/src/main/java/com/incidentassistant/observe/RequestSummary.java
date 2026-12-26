package com.incidentassistant.observe;

/**
 * The last 7 days. slowMs: 95 of 100 requests were faster. backgroundTokens: not used for a message, but to read
 * incidents, check the accuracy or open a chat.
 */
record RequestSummary(
        int requests,
        int failed,
        int notUnderstood,
        int averageMs,
        int slowMs,
        long inputTokens,
        long outputTokens,
        long backgroundTokens,
        int failedAiCalls) {}
