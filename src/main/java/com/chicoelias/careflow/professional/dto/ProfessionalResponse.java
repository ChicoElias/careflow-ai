package com.chicoelias.careflow.professional.dto;

public record ProfessionalResponse(
        Long id,
        String fullName,
        String specialty,
        String email,
        String phone,
        boolean active
) {
}
