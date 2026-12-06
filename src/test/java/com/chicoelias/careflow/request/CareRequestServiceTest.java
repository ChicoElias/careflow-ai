package com.chicoelias.careflow.request;

import com.chicoelias.careflow.audit.service.RequestHistoryService;
import com.chicoelias.careflow.common.exception.BusinessException;
import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.patient.service.PatientService;
import com.chicoelias.careflow.professional.model.Professional;
import com.chicoelias.careflow.professional.service.ProfessionalService;
import com.chicoelias.careflow.request.dto.RequestStatusUpdateRequest;
import com.chicoelias.careflow.request.mapper.CareRequestMapper;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;
import com.chicoelias.careflow.request.repository.CareRequestRepository;
import com.chicoelias.careflow.request.service.CareRequestService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CareRequestServiceTest {

    @Mock
    private CareRequestRepository careRequestRepository;
    @Mock
    private CareRequestMapper careRequestMapper;
    @Mock
    private PatientService patientService;
    @Mock
    private ProfessionalService professionalService;
    @Mock
    private RequestHistoryService requestHistoryService;

    @InjectMocks
    private CareRequestService careRequestService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        TestingAuthenticationToken authentication = new TestingAuthenticationToken(
                new com.chicoelias.careflow.auth.service.CareFlowUserDetails(
                        com.chicoelias.careflow.auth.model.User.builder()
                                .id(99L)
                                .fullName("Test User")
                                .email("test@example.com")
                                .passwordHash("encoded")
                                .role(com.chicoelias.careflow.auth.model.Role.ADMIN)
                                .active(true)
                                .build()
                ),
                null
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void shouldUpdateStatusAndRecordHistory() {
        CareRequest careRequest = CareRequest.builder()
                .id(10L)
                .patient(Patient.builder().id(1L).firstName("Laura").lastName("Mendez").build())
                .assignedProfessional(Professional.builder().id(2L).fullName("Dr. Sofia").build())
                .category(RequestCategory.GENERAL)
                .status(RequestStatus.PENDING)
                .priority(PriorityLevel.MEDIUM)
                .title("Title")
                .description("Description")
                .build();

        when(careRequestRepository.findById(10L)).thenReturn(Optional.of(careRequest));
        when(careRequestRepository.save(any(CareRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(careRequestMapper.toResponse(any(CareRequest.class))).thenCallRealMethod();

        var response = careRequestService.updateStatus(10L, new RequestStatusUpdateRequest(RequestStatus.IN_REVIEW, "Initial review"));

        assertThat(response.status()).isEqualTo(RequestStatus.IN_REVIEW);
        verify(requestHistoryService).recordStatusChange(careRequest, RequestStatus.PENDING, RequestStatus.IN_REVIEW, "Initial review", 99L);
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        CareRequest careRequest = CareRequest.builder()
                .id(10L)
                .status(RequestStatus.PENDING)
                .build();

        when(careRequestRepository.findById(10L)).thenReturn(Optional.of(careRequest));

        assertThatThrownBy(() -> careRequestService.updateStatus(10L, new RequestStatusUpdateRequest(RequestStatus.COMPLETED, "skip")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid status transition");

        verify(careRequestRepository, never()).save(any(CareRequest.class));
        verify(requestHistoryService, never()).recordStatusChange(any(), any(), any(), any(), any());
    }
}
