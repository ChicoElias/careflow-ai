package com.chicoelias.careflow.request.service;

import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.PriorityLevel;
import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.request.model.RequestStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public final class CareRequestSpecifications {

    private CareRequestSpecifications() {
    }

    public static Specification<CareRequest> withFilters(RequestStatus status,
                                                         PriorityLevel priority,
                                                         RequestCategory category,
                                                         String patientName) {
        return Specification.allOf(
                byStatus(status),
                byPriority(priority),
                byCategory(category),
                byPatientName(patientName)
        );
    }

    private static Specification<CareRequest> byStatus(RequestStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    private static Specification<CareRequest> byPriority(PriorityLevel priority) {
        return (root, query, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority);
    }

    private static Specification<CareRequest> byCategory(RequestCategory category) {
        return (root, query, cb) -> category == null ? null : cb.equal(root.get("category"), category);
    }

    private static Specification<CareRequest> byPatientName(String patientName) {
        return (root, query, cb) -> {
            if (patientName == null || patientName.isBlank()) {
                return null;
            }
            String likePattern = "%" + patientName.toLowerCase() + "%";
            Join<Object, Object> patientJoin = root.join("patient", JoinType.INNER);
            return cb.or(
                    cb.like(cb.lower(patientJoin.get("firstName")), likePattern),
                    cb.like(cb.lower(patientJoin.get("lastName")), likePattern)
            );
        };
    }
}
