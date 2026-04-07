package com.chicoelias.careflow.patient;

import com.chicoelias.careflow.common.exception.BusinessException;
import com.chicoelias.careflow.patient.dto.PatientCreateRequest;
import com.chicoelias.careflow.patient.mapper.PatientMapper;
import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.patient.repository.PatientRepository;
import com.chicoelias.careflow.patient.service.PatientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private PatientMapper patientMapper;

    @InjectMocks
    private PatientService patientService;

    @Test
    void shouldRejectDuplicateNationalId() {
        PatientCreateRequest request = new PatientCreateRequest(
                "Laura",
                "Mendez",
                "CL-12345678-9",
                LocalDate.of(1988, 5, 20),
                "+56911112222",
                "laura@example.com",
                "Street 123"
        );

        when(patientRepository.existsByNationalIdAndDeletedFalse("CL-12345678-9")).thenReturn(true);

        assertThatThrownBy(() -> patientService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("same national ID");

        verify(patientMapper, never()).toEntity(request);
        verify(patientRepository, never()).save(org.mockito.ArgumentMatchers.any(Patient.class));
    }
}
