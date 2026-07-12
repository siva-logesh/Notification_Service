package com.Projects.NotificationService.exceptions;

public class InsufficientCreditsException extends RuntimeException {
    public InsufficientCreditsException() {
        super("Insufficient credits to send email");
    }
}
