package com.incidentassistant.quality;

/** Real conversations of the last 30 days. */
record LiveUse(int chats, int solved, int sentToSupport, int useful, int notUseful) {}
