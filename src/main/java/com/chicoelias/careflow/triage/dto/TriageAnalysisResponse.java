package com.chicoelias.careflow.triage.dto;

import com.chicoelias.careflow.request.model.PriorityLevel;

public record TriageAnalysisResponse(
        String aiSummary,
        PriorityLevel aiSuggestedPriority,
        String aiReason
) {
}
