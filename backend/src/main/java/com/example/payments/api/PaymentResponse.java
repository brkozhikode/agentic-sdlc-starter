package com.example.payments.api;

import com.example.payments.domain.Payment;
import java.time.Instant;
import java.util.UUID;

/** Amount is a string so that JavaScript clients never round it. */
public record PaymentResponse(
    UUID id,
    String debtorAccount,
    String creditorAccount,
    String amount,
    String currency,
    String status,
    Instant createdAt) {

  static PaymentResponse from(Payment payment) {
    return new PaymentResponse(
        payment.id(),
        payment.debtorAccount(),
        payment.creditorAccount(),
        payment.money().amount().toPlainString(),
        payment.money().currency().getCurrencyCode(),
        payment.status().name(),
        payment.createdAt());
  }
}
