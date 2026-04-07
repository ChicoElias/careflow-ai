package com.chicoelias.careflow.auth.dto;

import com.chicoelias.careflow.auth.model.Role;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        Long userId,
        String fullName,
        String email,
        Role role
) {
}
