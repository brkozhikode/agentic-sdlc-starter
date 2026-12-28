package com.example.payments.domain;

import java.util.Optional;
import java.util.UUID;

/** Port. The adapter lives in the infrastructure package. */
public interface PaymentRepository {

  /**
   * Stores the payment and its key together.
   *
   * @throws IdempotencyKeyTakenException if a payment with this key exists
   */
  void add(Payment payment, String idempotencyKey);

  Optional<Payment> findById(UUID id);

  Optional<Payment> findByIdempotencyKey(String idempotencyKey);
}
