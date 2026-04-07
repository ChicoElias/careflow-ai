package com.chicoelias.careflow.professional.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfessionalCreateRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 120) String specialty,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 30) @Pattern(regexp = "^[+0-9()\\-\\s]{7,30}$", message = "must be a valid phone number") String phone,
        @NotNull Boolean active
) {
}
