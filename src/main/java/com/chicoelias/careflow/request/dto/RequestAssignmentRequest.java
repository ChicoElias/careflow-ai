package com.chicoelias.careflow.request.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RequestAssignmentRequest(
        @NotNull Long professionalId,
        @Size(max = 500) String comment
) {
}
