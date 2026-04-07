package com.chicoelias.careflow.triage;

import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.triage.dto.TriagePreviewRequest;
import com.chicoelias.careflow.triage.service.LocalMockTriageAiService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TriageServiceTest {

    private final LocalMockTriageAiService triageAiService = new LocalMockTriageAiService();

    @Test
    void shouldSuggestCriticalPriorityForHighRiskKeywords() {
        var response = triageAiService.analyze(
                RequestCategory.MENTAL_HEALTH,
                "Urgent mental health follow-up",
                "Patient reports suicidal ideation and worsening symptoms."
        );

        assertThat(response.aiSuggestedPriority()).isEqualTo(PriorityLevel.CRITICAL);
        assertThat(response.aiReason()).contains("Critical keywords");
    }

    @Test
    void shouldReturnPreviewAnalysis() {
        TriagePreviewRequest request = new TriagePreviewRequest(
                RequestCategory.PEDIATRIC,
                "Pediatric fever",
                "Child with recurring fever and mild abdominal pain."
        );

        var response = triageAiService.analyze(request.category(), request.title(), request.description());

        assertThat(response.aiSuggestedPriority()).isEqualTo(PriorityLevel.MEDIUM);
        assertThat(response.aiSummary()).contains("Pediatric fever");
    }
}
