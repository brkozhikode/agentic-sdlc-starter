package com.example.payments.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

  private final InMemoryPayments payments = new InMemoryPayments();
  private final PaymentService service =
      new PaymentService(payments, Clock.fixed(NOW, ZoneOffset.UTC));

  @Test
  void storesTheNewPayment() {
    var created = service.create("DEBTOR01", "CREDITOR01", Money.of(BigDecimal.TEN, "GBP"));

    assertThat(service.get(created.id())).isEqualTo(created);
    assertThat(created.createdAt()).isEqualTo(Instant.parse("2026-01-02T03:04:05.123456Z"));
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

    @Override
    public void add(Payment payment) {
      rows.put(payment.id(), payment);
    }

    @Override
    public Optional<Payment> findById(UUID id) {
      return Optional.ofNullable(rows.get(id));
    }
  }
}
