package com.chicoelias.careflow.audit.dto;

import com.chicoelias.careflow.request.model.RequestStatus;

import java.time.OffsetDateTime;

public record RequestHistoryResponse(
        Long id,
        Long requestId,
        RequestStatus previousStatus,
        RequestStatus newStatus,
        String comment,
        Long changedByUserId,
        String changedByUserName,
        OffsetDateTime changedAt
) {
}
