package com.chicoelias.careflow.integration;

import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.patient.repository.PatientRepository;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;
import com.chicoelias.careflow.request.repository.CareRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TriageIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private CareRequestRepository requestRepository;

    @Test
    void shouldAnalyzePreviewAndPersistedRequest() throws Exception {
        String token = authenticate();

        mockMvc.perform(post("/api/v1/triage/preview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "MENTAL_HEALTH",
                                  "title": "Urgent follow-up",
                                  "description": "Patient reports suicidal ideation and worsening symptoms."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aiSuggestedPriority").value("CRITICAL"));

        Patient patient = patientRepository.save(Patient.builder()
                .firstName("Andrea")
                .lastName("Lopez")
                .nationalId("CL-11111111-1")
                .birthDate(LocalDate.of(1992, 1, 10))
                .phone("+56988887777")
                .email("andrea@example.com")
                .address("Street 45")
                .deleted(false)
                .build());

        CareRequest request = requestRepository.save(CareRequest.builder()
                .patient(patient)
                .category(RequestCategory.CHRONIC)
                .status(RequestStatus.PENDING)
                .priority(PriorityLevel.MEDIUM)
                .title("Respiratory condition follow-up")
                .description("Patient reports worsening shortness of breath and medication issues.")
                .build());

        mockMvc.perform(post("/api/v1/triage/" + request.getId() + "/analyze")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aiSuggestedPriority").value("HIGH"))
                .andExpect(jsonPath("$.aiSummary").exists());
    }
}
