package com.requestmanagement.system.entity.enums;

public enum RequestStatus {
    DRAFT,
    PENDING_MANAGER,
    PENDING_HR,
    PENDING_ADMIN,
    PENDING_FINANCE,
    PENDING_IT_ADMIN,
    APPROVED,
    DECLINED;

    public boolean isTerminal(){
        return this == APPROVED || this == DECLINED;
    }
}
