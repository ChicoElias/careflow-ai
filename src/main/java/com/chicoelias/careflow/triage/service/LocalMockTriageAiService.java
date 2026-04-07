package com.chicoelias.careflow.triage.service;

import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.triage.dto.TriageAnalysisResponse;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class LocalMockTriageAiService implements TriageAiService {

    @Override
    public TriageAnalysisResponse analyze(RequestCategory category, String title, String description) {
        String normalized = (title + " " + description).toLowerCase(Locale.ROOT);

        PriorityLevel suggestedPriority = inferPriority(category, normalized);
        String summary = buildSummary(category, title, description);
        String reason = buildReason(category, suggestedPriority, normalized);

        return new TriageAnalysisResponse(summary, suggestedPriority, reason);
    }

    private PriorityLevel inferPriority(RequestCategory category, String normalizedText) {
        if (normalizedText.contains("suicid") || normalizedText.contains("chest pain") || normalizedText.contains("bleeding")) {
            return PriorityLevel.CRITICAL;
        }
        if (normalizedText.contains("worsening")
                || normalizedText.contains("urgent")
                || normalizedText.contains("shortness of breath")
                || category == RequestCategory.MENTAL_HEALTH
                || category == RequestCategory.CHRONIC) {
            return PriorityLevel.HIGH;
        }
        if (category == RequestCategory.PEDIATRIC || normalizedText.contains("pain") || normalizedText.contains("fever")) {
            return PriorityLevel.MEDIUM;
        }
        return PriorityLevel.LOW;
    }

    private String buildSummary(RequestCategory category, String title, String description) {
        String truncated = description.length() > 140 ? description.substring(0, 140) + "..." : description;
        return "Category " + category.name() + " request: " + title + ". Clinical context: " + truncated;
    }

    private String buildReason(RequestCategory category, PriorityLevel priorityLevel, String normalizedText) {
        if (priorityLevel == PriorityLevel.CRITICAL) {
            return "Critical keywords were detected in the request narrative, so immediate escalation is recommended.";
        }
        if (priorityLevel == PriorityLevel.HIGH) {
            return "The request contains risk signals or belongs to a category that usually requires rapid staff review.";
        }
        if (priorityLevel == PriorityLevel.MEDIUM) {
            return "The request appears clinically relevant but without immediate high-risk indicators.";
        }
        return "The request looks stable and can be handled through standard queue prioritization for " + category.name() + ".";
    }
}
