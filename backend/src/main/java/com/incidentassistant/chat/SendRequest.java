package com.incidentassistant.chat;

import jakarta.validation.constraints.Size;

/** Either typed text or the action of a pressed button. */
record SendRequest(
        @Size(max = 500) String text, @Size(max = 200) String action) {}
