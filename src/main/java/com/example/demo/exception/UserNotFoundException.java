package com.example.demo.exception;

public class UserNotFoundException extends RuntimeException {
    
    public UserNotFoundException(Long userId) {
        super("User with id " + userId + " not found");
    }
    
    public UserNotFoundException(Long userId, Throwable cause) {
        super("User with id " + userId + " not found", cause);
    }
}













