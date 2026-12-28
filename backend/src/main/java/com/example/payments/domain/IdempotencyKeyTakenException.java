package com.example.payments.domain;

/** Another request stored a payment with this key first. */
public class IdempotencyKeyTakenException extends RuntimeException {

  public IdempotencyKeyTakenException(Throwable cause) {
    super("The idempotency key is already in use", cause);
  }
}
