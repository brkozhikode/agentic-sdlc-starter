package com.example.payments.domain;

import java.util.UUID;

public class PaymentNotFoundException extends RuntimeException {

  public PaymentNotFoundException(UUID id) {
    super("Payment " + id + " was not found");
  }
}
