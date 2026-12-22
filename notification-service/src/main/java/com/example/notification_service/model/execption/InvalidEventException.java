package com.example.notification_service.model.execption;

public class InvalidEventException extends RuntimeException {
    public InvalidEventException(String message, Throwable cause) { super(message, cause); }
}
