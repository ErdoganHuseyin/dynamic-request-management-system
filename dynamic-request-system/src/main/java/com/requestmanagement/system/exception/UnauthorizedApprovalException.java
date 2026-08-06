package com.requestmanagement.system.exception;

public class UnauthorizedApprovalException extends RuntimeException{
    public UnauthorizedApprovalException(String message){
        super(message);
    }
}
