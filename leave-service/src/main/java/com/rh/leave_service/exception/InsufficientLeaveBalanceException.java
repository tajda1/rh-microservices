package com.rh.leave_service.exception;

public class InsufficientLeaveBalanceException extends RuntimeException {
    public InsufficientLeaveBalanceException(String message) {
        super(message);
    }

    public InsufficientLeaveBalanceException(Integer required, Integer available) {
        super(String.format("Insufficient leave balance. Required: %d days, Available: %d days", required, available));
    }
}
