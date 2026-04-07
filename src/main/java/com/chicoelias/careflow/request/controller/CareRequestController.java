package com.chicoelias.careflow.request.controller;

import com.chicoelias.careflow.common.config.PageResponse;
import com.chicoelias.careflow.request.dto.CareRequestCreateRequest;
import com.chicoelias.careflow.request.dto.CareRequestResponse;
import com.chicoelias.careflow.request.dto.RequestAssignmentRequest;
import com.chicoelias.careflow.request.dto.RequestStatusUpdateRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;
import com.chicoelias.careflow.request.service.CareRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Tag(name = "Care Requests")
public class CareRequestController {

    private final CareRequestService careRequestService;

    @PostMapping
    @Operation(summary = "Create a care request")
    public ResponseEntity<CareRequestResponse> create(@Valid @RequestBody CareRequestCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(careRequestService.create(request));
    }

    @GetMapping
    @Operation(summary = "List care requests with pagination")
    public ResponseEntity<PageResponse<CareRequestResponse>> getAll(@PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(careRequestService.getAll(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a care request by ID")
    public ResponseEntity<CareRequestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(careRequestService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update care request status")
    public ResponseEntity<CareRequestResponse> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody RequestStatusUpdateRequest request) {
        return ResponseEntity.ok(careRequestService.updateStatus(id, request));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign a professional to a care request")
    public ResponseEntity<CareRequestResponse> assign(@PathVariable Long id,
                                                      @Valid @RequestBody RequestAssignmentRequest request) {
        return ResponseEntity.ok(careRequestService.assignProfessional(id, request));
    }

    @GetMapping("/search")
    @Operation(summary = "Search care requests using basic filters")
    public ResponseEntity<PageResponse<CareRequestResponse>> search(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) PriorityLevel priority,
            @RequestParam(required = false) RequestCategory category,
            @RequestParam(required = false) String patientName,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(careRequestService.search(status, priority, category, patientName, pageable)));
    }
}
