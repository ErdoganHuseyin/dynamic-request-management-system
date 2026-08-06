package com.requestmanagement.system.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurrentUserProvider {
    @Value("${app.security.default-approver-id:1}")
    private Long defaultApproverId;

    public Long getCurrentUserId() {
        log.debug("[GEÇİCİ] SecurityContextHolder devre dışı, mock approverId={} kullanılıyor", defaultApproverId);
        return defaultApproverId;
    }
}
