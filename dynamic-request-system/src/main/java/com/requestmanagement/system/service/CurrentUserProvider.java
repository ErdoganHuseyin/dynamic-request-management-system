package com.requestmanagement.system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
public class CurrentUserProvider {

    private static final ThreadLocal<Long> CURRENT_USER = new ThreadLocal<>();

    @Value("${app.security.default-approver-id:1}")
    private Long defaultApproverId;


    public void setCurrentUserId(Long userId) {
        CURRENT_USER.set(userId);
    }


    public void clear() {
        CURRENT_USER.remove();
    }

    public Long getCurrentUserId() {
        Long fromRequest = CURRENT_USER.get();
        return fromRequest != null ? fromRequest : defaultApproverId;
    }
}
