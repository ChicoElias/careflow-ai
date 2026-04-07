package com.chicoelias.careflow.request.mapper;

import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.professional.model.Professional;
import com.chicoelias.careflow.request.dto.CareRequestCreateRequest;
import com.chicoelias.careflow.request.dto.CareRequestResponse;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestStatus;
import org.springframework.stereotype.Component;

@Component
public class CareRequestMapper {

    public CareRequest toEntity(CareRequestCreateRequest request, Patient patient, Professional assignedProfessional) {
        return CareRequest.builder()
                .patient(patient)
                .assignedProfessional(assignedProfessional)
                .category(request.category())
                .status(RequestStatus.PENDING)
                .priority(request.priority() == null ? PriorityLevel.MEDIUM : request.priority())
                .title(request.title())
                .description(request.description())
                .build();
    }

    public CareRequestResponse toResponse(CareRequest careRequest) {
        return new CareRequestResponse(
                careRequest.getId(),
                careRequest.getPatient().getId(),
                careRequest.getPatient().getFirstName() + " " + careRequest.getPatient().getLastName(),
                careRequest.getAssignedProfessional() != null ? careRequest.getAssignedProfessional().getId() : null,
                careRequest.getAssignedProfessional() != null ? careRequest.getAssignedProfessional().getFullName() : null,
                careRequest.getCategory(),
                careRequest.getStatus(),
                careRequest.getPriority(),
                careRequest.getTitle(),
                careRequest.getDescription(),
                careRequest.getAiSummary(),
                careRequest.getAiSuggestedPriority(),
                careRequest.getAiReason(),
                careRequest.getCreatedAt(),
                careRequest.getUpdatedAt()
        );
    }
}
