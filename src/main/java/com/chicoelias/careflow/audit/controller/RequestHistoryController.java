package com.chicoelias.careflow.audit.controller;

import com.chicoelias.careflow.audit.dto.RequestHistoryResponse;
import com.chicoelias.careflow.audit.service.RequestHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Tag(name = "Audit")
public class RequestHistoryController {

    private final RequestHistoryService requestHistoryService;

    @GetMapping("/{id}/history")
    @Operation(summary = "Get status change history for a care request")
    public ResponseEntity<List<RequestHistoryResponse>> getHistory(@PathVariable Long id) {
        return ResponseEntity.ok(requestHistoryService.getByRequestId(id));
    }
}
