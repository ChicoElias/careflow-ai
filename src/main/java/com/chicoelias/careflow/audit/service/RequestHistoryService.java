package com.chicoelias.careflow.audit.service;

import com.chicoelias.careflow.audit.dto.RequestHistoryResponse;
import com.chicoelias.careflow.audit.mapper.RequestHistoryMapper;
import com.chicoelias.careflow.audit.model.RequestHistory;
import com.chicoelias.careflow.audit.repository.RequestHistoryRepository;
import com.chicoelias.careflow.auth.model.User;
import com.chicoelias.careflow.auth.repository.UserRepository;
import com.chicoelias.careflow.common.exception.ResourceNotFoundException;
import com.chicoelias.careflow.request.model.CareRequest;
import com.chicoelias.careflow.request.model.RequestStatus;
import com.chicoelias.careflow.request.repository.CareRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestHistoryService {

    private final RequestHistoryRepository requestHistoryRepository;
    private final UserRepository userRepository;
    private final CareRequestRepository careRequestRepository;
    private final RequestHistoryMapper requestHistoryMapper;

    @Transactional
    public void recordStatusChange(CareRequest careRequest,
                                   RequestStatus previousStatus,
                                   RequestStatus newStatus,
                                   String comment,
                                   Long changedByUserId) {
        User changedBy = userRepository.findById(changedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + changedByUserId));

        RequestHistory history = RequestHistory.builder()
                .careRequest(careRequest)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .comment(comment)
                .changedBy(changedBy)
                .changedAt(OffsetDateTime.now())
                .build();

        requestHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<RequestHistoryResponse> getByRequestId(Long requestId) {
        if (!careRequestRepository.existsById(requestId)) {
            throw new ResourceNotFoundException("Care request not found with id " + requestId);
        }
        return requestHistoryRepository.findByCareRequestIdOrderByChangedAtAsc(requestId)
                .stream()
                .map(requestHistoryMapper::toResponse)
                .toList();
    }
}
