package com.example.payments.domain;

import java.util.Optional;
import java.util.UUID;

/** Port. The adapter lives in the infrastructure package. */
public interface PaymentRepository {

  void add(Payment payment);

  Optional<Payment> findById(UUID id);
}
