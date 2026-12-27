package com.example.payments.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PaymentTest {

  private static final Money TEN_POUNDS = Money.of(BigDecimal.TEN, "GBP");
  private static final Instant NOW = Instant.parse("2026-01-02T03:04:05Z");

  @Test
  void newPaymentIsReceived() {
    var payment = receive("DEBTOR01", "CREDITOR01");

    assertThat(payment.status()).isEqualTo(PaymentStatus.RECEIVED);
    assertThat(payment.createdAt()).isEqualTo(NOW);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"", "ABCD", "lowercase1", "HAS SPACE1"})
  void rejectsInvalidAccounts(String account) {
    assertThatThrownBy(() -> receive(account, "CREDITOR01"))
        .isInstanceOf(InvalidPaymentException.class)
        .hasMessage("Debtor account is not valid");
    assertThatThrownBy(() -> receive("DEBTOR01", account))
        .isInstanceOf(InvalidPaymentException.class)
        .hasMessage("Creditor account is not valid");
  }

  @Test
  void rejectsPayingTheSameAccount() {
    assertThatThrownBy(() -> receive("DEBTOR01", "DEBTOR01"))
        .isInstanceOf(InvalidPaymentException.class)
        .hasMessage("Debtor and creditor accounts must differ");
  }

  private static Payment receive(String debtor, String creditor) {
    return Payment.receive(UUID.randomUUID(), debtor, creditor, TEN_POUNDS, NOW);
  }
}
