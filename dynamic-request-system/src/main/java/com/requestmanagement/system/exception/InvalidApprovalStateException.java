package com.requestmanagement.system.exception;

public class InvalidApprovalStateException extends RuntimeException{
    public InvalidApprovalStateException(String message){
        super(message);
    }
}
