package com.chicoelias.careflow.patient.mapper;

import com.chicoelias.careflow.patient.dto.PatientCreateRequest;
import com.chicoelias.careflow.patient.dto.PatientResponse;
import com.chicoelias.careflow.patient.dto.PatientUpdateRequest;
import com.chicoelias.careflow.patient.model.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public Patient toEntity(PatientCreateRequest request) {
        return Patient.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .nationalId(request.nationalId())
                .birthDate(request.birthDate())
                .phone(request.phone())
                .email(request.email())
                .address(request.address())
                .deleted(false)
                .build();
    }

    public void updateEntity(Patient patient, PatientUpdateRequest request) {
        patient.setFirstName(request.firstName());
        patient.setLastName(request.lastName());
        patient.setNationalId(request.nationalId());
        patient.setBirthDate(request.birthDate());
        patient.setPhone(request.phone());
        patient.setEmail(request.email());
        patient.setAddress(request.address());
    }

    public PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getNationalId(),
                patient.getBirthDate(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }
}
