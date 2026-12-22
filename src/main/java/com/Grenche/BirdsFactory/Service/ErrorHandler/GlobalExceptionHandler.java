package com.Grenche.BirdsFactory.Service.ErrorHandler;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthError.class)
    public ResponseEntity<AuthErrorResponse> haveEmailUserException(AuthError ex) {
        System.out.println("Обрабатывается ошибка на haveEmailUserException");

        AuthErrorResponse authErrorResponse = new AuthErrorResponse();
        authErrorResponse.setErrorCode(ex.getErrorCode());
        authErrorResponse.setMessage(ex.getErrorCode());
        authErrorResponse.setHttpStatus(HttpStatus.EXPECTATION_FAILED.value());
        authErrorResponse.setPath("/api/register");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(authErrorResponse);

    }
}
