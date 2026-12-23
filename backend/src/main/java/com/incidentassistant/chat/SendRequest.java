package com.incidentassistant.chat;

import jakarta.validation.constraints.Size;

/** Ya to type kiya hua text, ya dabaye hue button ka action. */
record SendRequest(@Size(max = 500) String text, @Size(max = 200) String action) {}
