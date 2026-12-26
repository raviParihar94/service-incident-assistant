package com.incidentassistant.fix;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record StepRequest(
        @NotBlank @Size(max = 300) String instruction,
        @Size(max = 400) String explanation) {}
