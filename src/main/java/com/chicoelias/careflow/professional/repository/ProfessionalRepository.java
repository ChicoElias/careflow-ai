package com.chicoelias.careflow.professional.repository;

import com.chicoelias.careflow.professional.model.Professional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfessionalRepository extends JpaRepository<Professional, Long> {

    Page<Professional> findAllByActiveTrue(Pageable pageable);
}
