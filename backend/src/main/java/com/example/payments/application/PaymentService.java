package com.example.payments.application;

import com.example.payments.domain.Money;
import com.example.payments.domain.Payment;
import com.example.payments.domain.PaymentNotFoundException;
import com.example.payments.domain.PaymentRepository;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

  private final PaymentRepository payments;
  private final Clock clock;

  public PaymentService(PaymentRepository payments, Clock clock) {
    this.payments = payments;
    this.clock = clock;
  }

  @Transactional
  public Payment create(String debtorAccount, String creditorAccount, Money money) {
    // Microseconds: the finest precision that all three supported databases store.
    var now = clock.instant().truncatedTo(ChronoUnit.MICROS);
    var payment = Payment.receive(UUID.randomUUID(), debtorAccount, creditorAccount, money, now);
    payments.add(payment);
    return payment;
  }

  @Transactional(readOnly = true)
  public Payment get(UUID id) {
    return payments.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
  }
}
