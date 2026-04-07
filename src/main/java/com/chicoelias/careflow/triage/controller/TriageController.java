package com.chicoelias.careflow.triage.controller;

import com.chicoelias.careflow.triage.dto.TriageAnalysisResponse;
import com.chicoelias.careflow.triage.dto.TriagePreviewRequest;
import com.chicoelias.careflow.triage.service.TriageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/triage")
@RequiredArgsConstructor
@Tag(name = "Triage")
public class TriageController {

    private final TriageService triageService;

    @PostMapping("/{requestId}/analyze")
    @Operation(summary = "Analyze an existing request with the configured AI triage adapter")
    public ResponseEntity<TriageAnalysisResponse> analyze(@PathVariable Long requestId) {
        return ResponseEntity.ok(triageService.analyzeExistingRequest(requestId));
    }

    @PostMapping("/preview")
    @Operation(summary = "Preview triage analysis without persisting a request")
    public ResponseEntity<TriageAnalysisResponse> preview(@Valid @RequestBody TriagePreviewRequest request) {
        return ResponseEntity.ok(triageService.preview(request));
    }
}
