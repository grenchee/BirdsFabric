package com.Grenche.BirdsFactory.Service.ErrorHandler;


import lombok.Data;

@Data
public class AuthErrorResponse {

    private int httpStatus;

    private String errorCode;

    private String message;

    private String path;
}
