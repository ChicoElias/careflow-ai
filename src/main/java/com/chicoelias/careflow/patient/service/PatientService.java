package com.chicoelias.careflow.patient.service;

import com.chicoelias.careflow.common.exception.BusinessException;
import com.chicoelias.careflow.common.exception.ResourceNotFoundException;
import com.chicoelias.careflow.patient.dto.PatientCreateRequest;
import com.chicoelias.careflow.patient.dto.PatientResponse;
import com.chicoelias.careflow.patient.dto.PatientUpdateRequest;
import com.chicoelias.careflow.patient.mapper.PatientMapper;
import com.chicoelias.careflow.patient.model.Patient;
import com.chicoelias.careflow.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @Transactional
    public PatientResponse create(PatientCreateRequest request) {
        validateNationalIdForCreate(request.nationalId());
        Patient patient = patientMapper.toEntity(request);
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public Page<PatientResponse> getAll(Pageable pageable) {
        return patientRepository.findAllByDeletedFalse(pageable).map(patientMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(Long id) {
        return patientMapper.toResponse(findActivePatient(id));
    }

    @Transactional
    public PatientResponse update(Long id, PatientUpdateRequest request) {
        Patient patient = findActivePatient(id);
        validateNationalIdForUpdate(request.nationalId(), id);
        patientMapper.updateEntity(patient, request);
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    @Transactional
    public void delete(Long id) {
        Patient patient = findActivePatient(id);
        patient.setDeleted(true);
        patientRepository.save(patient);
    }

    @Transactional(readOnly = true)
    public Patient findActivePatient(Long id) {
        return patientRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }

    private void validateNationalIdForCreate(String nationalId) {
        if (patientRepository.existsByNationalIdAndDeletedFalse(nationalId)) {
            throw new BusinessException("A patient with the same national ID already exists");
        }
    }

    private void validateNationalIdForUpdate(String nationalId, Long id) {
        if (patientRepository.existsByNationalIdAndDeletedFalseAndIdNot(nationalId, id)) {
            throw new BusinessException("A patient with the same national ID already exists");
        }
    }
}
