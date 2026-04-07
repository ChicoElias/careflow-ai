package com.chicoelias.careflow.common.config;

import com.chicoelias.careflow.audit.model.RequestHistory;
import com.chicoelias.careflow.audit.repository.RequestHistoryRepository;
import com.chicoelias.careflow.auth.model.Role;
import com.chicoelias.careflow.auth.model.User;
import com.chicoelias.careflow.auth.repository.UserRepository;
import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.patient.repository.PatientRepository;
import com.chicoelias.careflow.professional.model.Professional;
import com.chicoelias.careflow.professional.repository.ProfessionalRepository;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;
import com.chicoelias.careflow.request.repository.CareRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final ProfessionalRepository professionalRepository;
    private final CareRequestRepository careRequestRepository;
    private final RequestHistoryRepository requestHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(User.builder()
                .fullName("Admin User")
                .email("admin@careflow.local")
                .passwordHash(passwordEncoder.encode("Admin123!"))
                .role(Role.ADMIN)
                .active(true)
                .build());

        userRepository.saveAll(List.of(
                User.builder()
                        .fullName("Staff User")
                        .email("staff@careflow.local")
                        .passwordHash(passwordEncoder.encode("Staff123!"))
                        .role(Role.STAFF)
                        .active(true)
                        .build(),
                User.builder()
                        .fullName("Professional User")
                        .email("professional@careflow.local")
                        .passwordHash(passwordEncoder.encode("Professional123!"))
                        .role(Role.PROFESSIONAL)
                        .active(true)
                        .build()
        ));

        Patient chronicPatient = patientRepository.save(Patient.builder()
                .firstName("Laura")
                .lastName("Mendez")
                .nationalId("CL-12345678-9")
                .birthDate(LocalDate.of(1988, 5, 20))
                .phone("+56911112222")
                .email("laura.mendez@example.com")
                .address("123 Main Street")
                .deleted(false)
                .build());

        Patient pediatricPatient = patientRepository.save(Patient.builder()
                .firstName("Tomas")
                .lastName("Rojas")
                .nationalId("CL-98765432-1")
                .birthDate(LocalDate.of(2016, 3, 10))
                .phone("+56933334444")
                .email("tomas.rojas@example.com")
                .address("456 Oak Avenue")
                .deleted(false)
                .build());

        Professional professional = professionalRepository.save(Professional.builder()
                .fullName("Dr. Sofia Torres")
                .specialty("General Medicine")
                .email("sofia.torres@careflow.local")
                .phone("+56955556666")
                .active(true)
                .build());

        CareRequest inReviewRequest = careRequestRepository.save(CareRequest.builder()
                .patient(chronicPatient)
                .assignedProfessional(professional)
                .category(RequestCategory.CHRONIC)
                .status(RequestStatus.IN_REVIEW)
                .priority(PriorityLevel.HIGH)
                .title("Chronic condition follow-up")
                .description("Patient reports worsening respiratory symptoms and medication shortages.")
                .aiSummary("Patient with chronic respiratory condition reporting symptom worsening and medication access issues.")
                .aiSuggestedPriority(PriorityLevel.HIGH)
                .aiReason("Respiratory symptom escalation combined with adherence risk suggests prompt review.")
                .build());

        requestHistoryRepository.save(RequestHistory.builder()
                .careRequest(inReviewRequest)
                .previousStatus(RequestStatus.PENDING)
                .newStatus(RequestStatus.IN_REVIEW)
                .comment("Reviewed by intake staff.")
                .changedBy(admin)
                .changedAt(OffsetDateTime.now())
                .build());

        careRequestRepository.save(CareRequest.builder()
                .patient(pediatricPatient)
                .category(RequestCategory.PEDIATRIC)
                .status(RequestStatus.PENDING)
                .priority(PriorityLevel.MEDIUM)
                .title("Pediatric consultation request")
                .description("Guardian requests pediatric assessment for recurring fever.")
                .build());

        log.info("Loaded demo data for CareFlow AI dev profile");
    }
}
