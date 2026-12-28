package com.example.payments.application;

import com.example.payments.domain.InvalidPaymentException;
import com.example.payments.domain.Payment;
import com.example.payments.domain.PaymentRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * One attempt to record a payment. It is a bean of its own so that each attempt that {@link
 * PaymentService} makes gets a new transaction.
 */
@Component
class PaymentRecorder {

  private final PaymentRepository payments;

  PaymentRecorder(PaymentRepository payments) {
    this.payments = payments;
  }

  /** Returns the original payment if the key was used before, and otherwise stores this one. */
  @Transactional
  public Payment record(String idempotencyKey, Payment payment) {
    var original = payments.findByIdempotencyKey(idempotencyKey);
    if (original.isEmpty()) {
      payments.add(payment, idempotencyKey);
      return payment;
    }
    if (!original.get().hasSameInstruction(payment)) {
      throw new InvalidPaymentException(
          "This Idempotency-Key was already used for a different payment");
    }
    return original.get();
  }
}
