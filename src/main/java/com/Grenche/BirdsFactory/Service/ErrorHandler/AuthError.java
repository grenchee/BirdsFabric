package com.Grenche.BirdsFactory.Service.ErrorHandler;

public class AuthError extends RuntimeException{


    private final String errorCode;

    public AuthError(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
