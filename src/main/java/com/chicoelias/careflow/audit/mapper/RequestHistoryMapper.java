package com.chicoelias.careflow.audit.mapper;

import com.chicoelias.careflow.audit.dto.RequestHistoryResponse;
import com.chicoelias.careflow.audit.model.RequestHistory;
import org.springframework.stereotype.Component;

@Component
public class RequestHistoryMapper {

    public RequestHistoryResponse toResponse(RequestHistory history) {
        return new RequestHistoryResponse(
                history.getId(),
                history.getCareRequest().getId(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getComment(),
                history.getChangedBy().getId(),
                history.getChangedBy().getFullName(),
                history.getChangedAt()
        );
    }
}
