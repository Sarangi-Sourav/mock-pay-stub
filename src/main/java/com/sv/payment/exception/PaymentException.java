package com.sv.payment.exception;

public class PaymentException extends RuntimeException {
    public PaymentException(String message, String webhookReadError) {
        super(message + webhookReadError);
    }
}
