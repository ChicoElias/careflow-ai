package com.chicoelias.careflow.audit.repository;

import com.chicoelias.careflow.audit.model.RequestHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestHistoryRepository extends JpaRepository<RequestHistory, Long> {

    @EntityGraph(attributePaths = {"careRequest", "changedBy"})
    List<RequestHistory> findByCareRequestIdOrderByChangedAtAsc(Long careRequestId);
}
