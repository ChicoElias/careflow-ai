package com.chicoelias.careflow.request.service;

import com.chicoelias.careflow.audit.service.RequestHistoryService;
import com.chicoelias.careflow.common.config.SecurityUtils;
import com.chicoelias.careflow.common.exception.BusinessException;
import com.chicoelias.careflow.common.exception.ResourceNotFoundException;
import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.patient.service.PatientService;
import com.chicoelias.careflow.professional.model.Professional;
import com.chicoelias.careflow.professional.service.ProfessionalService;
import com.chicoelias.careflow.request.dto.CareRequestCreateRequest;
import com.chicoelias.careflow.request.dto.CareRequestResponse;
import com.chicoelias.careflow.request.dto.RequestAssignmentRequest;
import com.chicoelias.careflow.request.dto.RequestStatusUpdateRequest;
import com.chicoelias.careflow.request.mapper.CareRequestMapper;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;
import com.chicoelias.careflow.request.repository.CareRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CareRequestService {

    private static final Map<RequestStatus, Set<RequestStatus>> ALLOWED_TRANSITIONS = Map.of(
            RequestStatus.PENDING, Set.of(RequestStatus.IN_REVIEW, RequestStatus.REJECTED),
            RequestStatus.IN_REVIEW, Set.of(RequestStatus.APPROVED, RequestStatus.REJECTED, RequestStatus.PENDING),
            RequestStatus.APPROVED, Set.of(RequestStatus.COMPLETED),
            RequestStatus.REJECTED, Set.of(),
            RequestStatus.COMPLETED, Set.of()
    );

    private final CareRequestRepository careRequestRepository;
    private final CareRequestMapper careRequestMapper;
    private final PatientService patientService;
    private final ProfessionalService professionalService;
    private final RequestHistoryService requestHistoryService;

    @Transactional
    public CareRequestResponse create(CareRequestCreateRequest request) {
        Patient patient = patientService.findActivePatient(request.patientId());
        Professional professional = request.assignedProfessionalId() != null
                ? professionalService.findActiveProfessional(request.assignedProfessionalId())
                : null;

        CareRequest entity = careRequestMapper.toEntity(request, patient, professional);
        return careRequestMapper.toResponse(careRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<CareRequestResponse> getAll(Pageable pageable) {
        return careRequestRepository.findAll(pageable).map(careRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CareRequestResponse getById(Long id) {
        return careRequestMapper.toResponse(findById(id));
    }

    @Transactional
    public CareRequestResponse updateStatus(Long id, RequestStatusUpdateRequest request) {
        CareRequest careRequest = findById(id);
        RequestStatus previousStatus = careRequest.getStatus();
        validateStatusTransition(previousStatus, request.status());

        careRequest.setStatus(request.status());
        CareRequest saved = careRequestRepository.save(careRequest);

        requestHistoryService.recordStatusChange(
                saved,
                previousStatus,
                request.status(),
                request.comment(),
                SecurityUtils.currentUserId()
        );

        return careRequestMapper.toResponse(saved);
    }

    @Transactional
    public CareRequestResponse assignProfessional(Long id, RequestAssignmentRequest request) {
        CareRequest careRequest = findById(id);
        Professional professional = professionalService.findActiveProfessional(request.professionalId());
        careRequest.setAssignedProfessional(professional);
        return careRequestMapper.toResponse(careRequestRepository.save(careRequest));
    }

    @Transactional(readOnly = true)
    public Page<CareRequestResponse> search(RequestStatus status,
                                            PriorityLevel priority,
                                            RequestCategory category,
                                            String patientName,
                                            Pageable pageable) {
        return careRequestRepository.findAll(
                        CareRequestSpecifications.withFilters(status, priority, category, patientName),
                        pageable
                )
                .map(careRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CareRequest findById(Long id) {
        return careRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Care request not found with id " + id));
    }

    private void validateStatusTransition(RequestStatus currentStatus, RequestStatus targetStatus) {
        if (currentStatus == targetStatus) {
            throw new BusinessException("The request is already in status " + targetStatus);
        }

        Set<RequestStatus> allowedStatuses = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());
        if (!allowedStatuses.contains(targetStatus)) {
            throw new BusinessException("Invalid status transition from " + currentStatus + " to " + targetStatus);
        }
    }
}
