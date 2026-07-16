package com.requestmanagement.system.entity.enums;

public enum RequestStatus {
    DRAFT,
    IN_APPROVAL,
    APPROVED,
    REJECTED;
    public boolean isTerminal(){
        return this == APPROVED || this == REJECTED;
    }
}
