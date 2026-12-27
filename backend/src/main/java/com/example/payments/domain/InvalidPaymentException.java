package com.example.payments.domain;

/** A payment breaks a business rule. The message is safe to show to the caller. */
public class InvalidPaymentException extends RuntimeException {

  public InvalidPaymentException(String message) {
    super(message);
  }

  public InvalidPaymentException(String message, Throwable cause) {
    super(message, cause);
  }
}
