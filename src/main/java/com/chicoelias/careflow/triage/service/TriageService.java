package com.chicoelias.careflow.triage.service;

import com.chicoelias.careflow.common.exception.ResourceNotFoundException;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.repository.CareRequestRepository;
import com.chicoelias.careflow.triage.dto.TriageAnalysisResponse;
import com.chicoelias.careflow.triage.dto.TriagePreviewRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TriageService {

    private final TriageAiService triageAiService;
    private final CareRequestRepository careRequestRepository;

    @Transactional
    public TriageAnalysisResponse analyzeExistingRequest(Long requestId) {
        CareRequest careRequest = careRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Care request not found with id " + requestId));

        TriageAnalysisResponse response = triageAiService.analyze(
                careRequest.getCategory(),
                careRequest.getTitle(),
                careRequest.getDescription()
        );

        careRequest.setAiSummary(response.aiSummary());
        careRequest.setAiSuggestedPriority(response.aiSuggestedPriority());
        careRequest.setAiReason(response.aiReason());

        return response;
    }

    public TriageAnalysisResponse preview(TriagePreviewRequest request) {
        return triageAiService.analyze(request.category(), request.title(), request.description());
    }
}
