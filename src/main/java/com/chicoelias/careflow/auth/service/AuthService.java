package com.chicoelias.careflow.auth.service;

import com.chicoelias.careflow.auth.dto.LoginRequest;
import com.chicoelias.careflow.auth.dto.LoginResponse;
import com.chicoelias.careflow.common.exception.InvalidCredentialsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CareFlowUserDetailsService userDetailsService;
    private final JwtTokenService jwtTokenService;

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        CareFlowUserDetails userDetails = (CareFlowUserDetails) userDetailsService.loadUserByUsername(request.email());
        String token = jwtTokenService.generateToken(userDetails);

        return new LoginResponse(
                token,
                "Bearer",
                jwtTokenService.getExpirationMillis() / 1000,
                userDetails.getId(),
                userDetails.getFullName(),
                userDetails.getEmail(),
                userDetails.getRole()
        );
    }
}
