package com.chicoelias.careflow.request.dto;

import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CareRequestCreateRequest(
        @NotNull Long patientId,
        Long assignedProfessionalId,
        @NotNull RequestCategory category,
        PriorityLevel priority,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 3000) String description
) {
}
