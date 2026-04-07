package com.chicoelias.careflow.common.config;

import com.chicoelias.careflow.auth.service.CareFlowUserDetails;
import com.chicoelias.careflow.common.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CareFlowUserDetails userDetails)) {
            throw new BusinessException("Authenticated user context is not available");
        }
        return userDetails.getId();
    }
}
