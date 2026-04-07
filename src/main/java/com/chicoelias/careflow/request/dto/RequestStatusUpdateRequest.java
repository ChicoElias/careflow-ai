package com.chicoelias.careflow.request.dto;

import com.chicoelias.careflow.request.model.RequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RequestStatusUpdateRequest(
        @NotNull RequestStatus status,
        @Size(max = 500) String comment
) {
}
