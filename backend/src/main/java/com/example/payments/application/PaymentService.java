package com.example.payments.application;

import com.example.payments.domain.IdempotencyKeyTakenException;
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

  private final PaymentRecorder recorder;
  private final PaymentRepository payments;
  private final Clock clock;

  public PaymentService(PaymentRecorder recorder, PaymentRepository payments, Clock clock) {
    this.recorder = recorder;
    this.payments = payments;
    this.clock = clock;
  }

  /** Not transactional: a database such as Postgres cannot go on after a failed insert. */
  public Payment create(
      String idempotencyKey, String debtorAccount, String creditorAccount, Money money) {
    // Microseconds: the finest precision that all three supported databases store.
    var now = clock.instant().truncatedTo(ChronoUnit.MICROS);
    var payment = Payment.receive(UUID.randomUUID(), debtorAccount, creditorAccount, money, now);
    try {
      return recorder.record(idempotencyKey, payment);
    } catch (IdempotencyKeyTakenException e) {
      // A simultaneous request won and has committed, so this attempt finds its payment.
      return recorder.record(idempotencyKey, payment);
    }
  }

  @Transactional(readOnly = true)
  public Payment get(UUID id) {
    return payments.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
  }
}
