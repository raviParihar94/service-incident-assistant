package com.incidentassistant.quality;

/**
 * Real conversations of the last 30 days. stepsGrounded: how many of stepsChecked are word for word in the
 * approved fix.
 */
record LiveUse(
        int chats, int solved, int sentToSupport, int useful, int notUseful, int stepsChecked, int stepsGrounded) {}
