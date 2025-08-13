package com.example.chatapp.util;

import com.example.chatapp.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ErrorResponseUtil {
    
    public static ResponseEntity<ErrorResponse> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("Bad Request", message, HttpStatus.BAD_REQUEST.value()));
    }
    
    public static ResponseEntity<ErrorResponse> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("Unauthorized", message, HttpStatus.UNAUTHORIZED.value()));
    }
    
    public static ResponseEntity<ErrorResponse> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("Forbidden", message, HttpStatus.FORBIDDEN.value()));
    }
    
    public static ResponseEntity<ErrorResponse> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Not Found", message, HttpStatus.NOT_FOUND.value()));
    }
    
    public static ResponseEntity<ErrorResponse> conflict(String message) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Conflict", message, HttpStatus.CONFLICT.value()));
    }
    
    public static ResponseEntity<ErrorResponse> internalServerError(String message) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal Server Error", message, HttpStatus.INTERNAL_SERVER_ERROR.value()));
    }
    
    public static ResponseEntity<ErrorResponse> customError(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(error, message, status.value()));
    }
}
