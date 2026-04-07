package com.chicoelias.careflow.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientUpdateRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotBlank @Size(max = 40) String nationalId,
        @NotNull @Past LocalDate birthDate,
        @Size(max = 30) @Pattern(regexp = "^[+0-9()\\-\\s]{7,30}$", message = "must be a valid phone number") String phone,
        @Email @Size(max = 120) String email,
        @Size(max = 255) String address
) {
}
