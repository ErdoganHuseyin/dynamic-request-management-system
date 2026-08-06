package com.requestmanagement.system.exception;

public class InvalidRequestStateException extends RuntimeException{
    public InvalidRequestStateException(String message){
        super(message);
    }
}
