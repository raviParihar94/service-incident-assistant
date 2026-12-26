package com.incidentassistant.fix;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

record FixRequest(
        @NotBlank @Size(max = 120) String problem,
        @Size(max = 20) List<@NotBlank @Size(max = 120) String> phrases,
        @NotBlank @Size(max = 60) String type,
        @NotBlank @Size(max = 60) String screen,
        @Size(max = 40) String errorCode,
        @Size(max = 300) String likelyCause,
        @Size(max = 160) String checklist,
        @NotNull Audience audience,
        @NotEmpty @Size(max = 15) List<@Valid @NotNull StepRequest> steps) {}
