package com.chicoelias.careflow.triage.dto;

import com.chicoelias.careflow.request.model.RequestCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TriagePreviewRequest(
        @NotNull RequestCategory category,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 3000) String description
) {
}
