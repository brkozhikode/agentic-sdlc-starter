package com.example.payments.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.payments.domain.Money;
import com.example.payments.domain.Payment;
import com.example.payments.domain.PaymentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** The same behaviour is checked on every supported database engine. */
abstract class PaymentRepositoryContract {

  @Autowired private PaymentRepository payments;

  @Test
  void readsBackExactlyWhatWasStored() {
    var payment =
        Payment.receive(
            UUID.randomUUID(),
            "DEBTOR01",
            "CREDITOR01",
            Money.of(new BigDecimal("999999999999999.99"), "GBP"),
            Instant.parse("2026-07-02T03:04:05.123456Z"));

    payments.add(payment);

    assertThat(payments.findById(payment.id())).contains(payment);
  }

  @Test
  void findsNothingForAnUnknownId() {
    assertThat(payments.findById(UUID.randomUUID())).isEmpty();
  }
}
