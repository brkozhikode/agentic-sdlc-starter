package com.example.payments.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.payments.domain.IdempotencyKeyTakenException;
import com.example.payments.domain.InvalidPaymentException;
import com.example.payments.domain.Money;
import com.example.payments.domain.Payment;
import com.example.payments.domain.PaymentNotFoundException;
import com.example.payments.domain.PaymentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PaymentServiceTest {

  private static final Instant NOW = Instant.parse("2026-01-02T03:04:05.123456789Z");
  private static final Money TEN_POUNDS = Money.of(BigDecimal.TEN, "GBP");

  private final InMemoryPayments payments = new InMemoryPayments();
  private final PaymentService service =
      new PaymentService(new PaymentRecorder(payments), payments, Clock.fixed(NOW, ZoneOffset.UTC));

  @Test
  void storesTheNewPayment() {
    var created = service.create("key-1", "DEBTOR01", "CREDITOR01", TEN_POUNDS);

    assertThat(service.get(created.id())).isEqualTo(created);
    assertThat(created.createdAt()).isEqualTo(Instant.parse("2026-01-02T03:04:05.123456Z"));
  }

  @Test
  void returnsTheOriginalPaymentForARepeatedRequest() {
    var original = service.create("key-1", "DEBTOR01", "CREDITOR01", TEN_POUNDS);

    var repeated = service.create("key-1", "DEBTOR01", "CREDITOR01", TEN_POUNDS);

    assertThat(repeated).isEqualTo(original);
    assertThat(payments.rows).hasSize(1);
  }

  @Test
  void storesTheSamePaymentAgainUnderANewKey() {
    service.create("key-1", "DEBTOR01", "CREDITOR01", TEN_POUNDS);
    service.create("key-2", "DEBTOR01", "CREDITOR01", TEN_POUNDS);

    assertThat(payments.rows).hasSize(2);
  }

  @Test
  void rejectsAKeyThatWasUsedForADifferentPayment() {
    service.create("key-1", "DEBTOR01", "CREDITOR01", TEN_POUNDS);

    assertThatThrownBy(() -> service.create("key-1", "DEBTOR01", "CREDITOR02", TEN_POUNDS))
        .isInstanceOf(InvalidPaymentException.class)
        .hasMessage("This Idempotency-Key was already used for a different payment");
    assertThat(payments.rows).hasSize(1);
  }

  @Test
  void returnsThePaymentOfASimultaneousRequestThatWon() {
    var winner =
        Payment.receive(UUID.randomUUID(), "DEBTOR01", "CREDITOR01", TEN_POUNDS, Instant.EPOCH);
    payments.beforeNextAdd = () -> payments.add(winner, "key-1");

    var result = service.create("key-1", "DEBTOR01", "CREDITOR01", TEN_POUNDS);

    assertThat(result).isEqualTo(winner);
    assertThat(payments.rows).hasSize(1);
  }

  @Test
  void reportsAnUnknownPayment() {
    var id = UUID.randomUUID();

    assertThatThrownBy(() -> service.get(id))
        .isInstanceOf(PaymentNotFoundException.class)
        .hasMessageContaining(id.toString());
  }

  private static final class InMemoryPayments implements PaymentRepository {
    private final Map<UUID, Payment> rows = new HashMap<>();
    private final Map<String, UUID> keys = new HashMap<>();
    private Runnable beforeNextAdd = () -> {};

    @Override
    public void add(Payment payment, String idempotencyKey) {
      var race = beforeNextAdd;
      beforeNextAdd = () -> {};
      race.run();
      if (keys.putIfAbsent(idempotencyKey, payment.id()) != null) {
        throw new IdempotencyKeyTakenException(null);
      }
      rows.put(payment.id(), payment);
    }

    @Override
    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
      return Optional.ofNullable(keys.get(idempotencyKey)).map(rows::get);
    }

    @Override
    public Optional<Payment> findById(UUID id) {
      return Optional.ofNullable(rows.get(id));
    }
  }
}
