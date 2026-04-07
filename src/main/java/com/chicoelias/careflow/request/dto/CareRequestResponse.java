package com.chicoelias.careflow.request.dto;

import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;

import java.time.OffsetDateTime;

public record CareRequestResponse(
        Long id,
        Long patientId,
        String patientFullName,
        Long assignedProfessionalId,
        String assignedProfessionalName,
        RequestCategory category,
        RequestStatus status,
        PriorityLevel priority,
        String title,
        String description,
        String aiSummary,
        PriorityLevel aiSuggestedPriority,
        String aiReason,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
