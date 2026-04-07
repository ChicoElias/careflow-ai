package com.chicoelias.careflow.professional.service;

import com.chicoelias.careflow.common.exception.ResourceNotFoundException;
import com.chicoelias.careflow.professional.dto.ProfessionalCreateRequest;
import com.chicoelias.careflow.professional.dto.ProfessionalResponse;
import com.chicoelias.careflow.professional.mapper.ProfessionalMapper;
import com.chicoelias.careflow.professional.model.Professional;
import com.chicoelias.careflow.professional.repository.ProfessionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfessionalService {

    private final ProfessionalRepository professionalRepository;
    private final ProfessionalMapper professionalMapper;

    @Transactional
    public ProfessionalResponse create(ProfessionalCreateRequest request) {
        Professional professional = professionalMapper.toEntity(request);
        return professionalMapper.toResponse(professionalRepository.save(professional));
    }

    @Transactional(readOnly = true)
    public Page<ProfessionalResponse> getAll(Pageable pageable) {
        return professionalRepository.findAllByActiveTrue(pageable).map(professionalMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProfessionalResponse getById(Long id) {
        return professionalMapper.toResponse(findActiveProfessional(id));
    }

    @Transactional(readOnly = true)
    public Professional findActiveProfessional(Long id) {
        return professionalRepository.findById(id)
                .filter(Professional::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Professional not found with id " + id));
    }
}
