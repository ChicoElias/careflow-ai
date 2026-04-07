package com.chicoelias.careflow.patient.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record PatientResponse(
        Long id,
        String firstName,
        String lastName,
        String nationalId,
        LocalDate birthDate,
        String phone,
        String email,
        String address,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
