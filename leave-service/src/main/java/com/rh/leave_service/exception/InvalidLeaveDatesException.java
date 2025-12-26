package com.rh.leave_service.exception;

public class InvalidLeaveDatesException extends RuntimeException {
    public InvalidLeaveDatesException(String message) {
        super(message);
    }
}
