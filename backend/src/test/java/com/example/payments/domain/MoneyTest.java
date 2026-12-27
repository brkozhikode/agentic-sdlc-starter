package com.example.payments.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MoneyTest {

  @ParameterizedTest
  @CsvSource({"10,GBP,10.00", "10.500,GBP,10.50", "500,JPY,500", "1.234,KWD,1.234"})
  void holdsAmountAtCurrencyPrecision(BigDecimal amount, String currency, String expected) {
    assertThat(Money.of(amount, currency).amount().toPlainString()).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({
    "0,GBP,Amount must be greater than zero",
    "-1,GBP,Amount must be greater than zero",
    "1.001,GBP,GBP amounts allow at most 2 decimal places",
    "1.5,JPY,JPY amounts allow at most 0 decimal places",
    "1,ZZZ,Unknown currency: ZZZ",
    "1,XAU,XAU cannot be used for payments",
    "1000000000000000,GBP,Amount is too large"
  })
  void rejectsInvalidMoney(BigDecimal amount, String currency, String message) {
    assertThatThrownBy(() -> Money.of(amount, currency))
        .isInstanceOf(InvalidPaymentException.class)
        .hasMessage(message);
  }

  @Test
  void acceptsTheLargestSupportedAmount() {
    var largest = new BigDecimal("999999999999999.99");

    assertThat(Money.of(largest, "GBP").amount()).isEqualTo(largest);
  }
}
