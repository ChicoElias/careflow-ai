package com.chicoelias.careflow.professional.mapper;

import com.chicoelias.careflow.professional.dto.ProfessionalCreateRequest;
import com.chicoelias.careflow.professional.dto.ProfessionalResponse;
import com.chicoelias.careflow.professional.model.Professional;
import org.springframework.stereotype.Component;

@Component
public class ProfessionalMapper {

    public Professional toEntity(ProfessionalCreateRequest request) {
        return Professional.builder()
                .fullName(request.fullName())
                .specialty(request.specialty())
                .email(request.email())
                .phone(request.phone())
                .active(request.active())
                .build();
    }

    public ProfessionalResponse toResponse(Professional professional) {
        return new ProfessionalResponse(
                professional.getId(),
                professional.getFullName(),
                professional.getSpecialty(),
                professional.getEmail(),
                professional.getPhone(),
                professional.isActive()
        );
    }
}
