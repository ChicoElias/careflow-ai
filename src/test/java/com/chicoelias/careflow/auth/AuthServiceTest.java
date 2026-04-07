package com.chicoelias.careflow.auth;

import com.chicoelias.careflow.auth.dto.LoginRequest;
import com.chicoelias.careflow.auth.model.Role;
import com.chicoelias.careflow.auth.model.User;
import com.chicoelias.careflow.auth.service.AuthService;
import com.chicoelias.careflow.auth.service.CareFlowUserDetails;
import com.chicoelias.careflow.auth.service.CareFlowUserDetailsService;
import com.chicoelias.careflow.auth.service.JwtTokenService;
import com.chicoelias.careflow.common.exception.InvalidCredentialsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private CareFlowUserDetailsService userDetailsService;
    @Mock
    private JwtTokenService jwtTokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldReturnJwtWhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest("admin@careflow.local", "Admin123!");
        CareFlowUserDetails userDetails = new CareFlowUserDetails(User.builder()
                .id(1L)
                .fullName("Admin User")
                .email("admin@careflow.local")
                .passwordHash("encoded")
                .role(Role.ADMIN)
                .active(true)
                .build());

        when(userDetailsService.loadUserByUsername(request.email())).thenReturn(userDetails);
        when(jwtTokenService.generateToken(userDetails)).thenReturn("jwt-token");
        when(jwtTokenService.getExpirationMillis()).thenReturn(3600000L);

        var response = authService.login(request);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("admin@careflow.local");
        verify(authenticationManager).authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
    }

    @Test
    void shouldThrowWhenCredentialsAreInvalid() {
        LoginRequest request = new LoginRequest("admin@careflow.local", "wrong");
        when(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password())))
                .thenThrow(new BadCredentialsException("bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid credentials");
    }
}
