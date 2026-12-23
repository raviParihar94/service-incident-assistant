package com.incidentassistant.chat;

import jakarta.validation.constraints.Size;

record StartRequest(@Size(max = 40) String screen) {}
