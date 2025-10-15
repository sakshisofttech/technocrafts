package com.example.demo;

import java.net.ConnectException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
    // ✅ Optional: handle Netty's wrapped exception using class name check
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAll(Exception ex) {
        // check for Netty AnnotatedConnectException
        if (ex.getClass().getName().equals("io.netty.channel.AbstractChannel$AnnotatedConnectException")
                || ex.getCause() instanceof ConnectException) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Backend service is not running or not reachable");
        }

        // fallback for all other exceptions
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Unexpected error: " + ex.getMessage());
    }
}
