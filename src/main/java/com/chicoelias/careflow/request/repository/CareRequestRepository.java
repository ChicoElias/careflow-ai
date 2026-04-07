package com.chicoelias.careflow.request.repository;

import com.chicoelias.careflow.request.model.CareRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

public interface CareRequestRepository extends JpaRepository<CareRequest, Long>, JpaSpecificationExecutor<CareRequest> {

    @Override
    @EntityGraph(attributePaths = {"patient", "assignedProfessional"})
    Page<CareRequest> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"patient", "assignedProfessional"})
    Page<CareRequest> findAll(Specification<CareRequest> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"patient", "assignedProfessional"})
    Optional<CareRequest> findById(Long id);
}
