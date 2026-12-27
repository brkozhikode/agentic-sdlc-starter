package com.example.payments.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/** A positive amount, held at the currency's own number of decimal places. */
public record Money(BigDecimal amount, Currency currency) {

  private static final int MAX_INTEGER_DIGITS = 15;

  public Money {
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(currency, "currency");
    if (amount.signum() <= 0) {
      throw new InvalidPaymentException("Amount must be greater than zero");
    }
    int decimals = currency.getDefaultFractionDigits();
    if (decimals < 0) {
      throw new InvalidPaymentException(currency + " cannot be used for payments");
    }
    try {
      amount = amount.setScale(decimals, RoundingMode.UNNECESSARY);
    } catch (ArithmeticException e) {
      throw new InvalidPaymentException(
          currency + " amounts allow at most " + decimals + " decimal places", e);
    }
    if (amount.precision() - amount.scale() > MAX_INTEGER_DIGITS) {
      throw new InvalidPaymentException("Amount is too large");
    }
  }

  public static Money of(BigDecimal amount, String currencyCode) {
    try {
      return new Money(amount, Currency.getInstance(currencyCode));
    } catch (IllegalArgumentException e) {
      throw new InvalidPaymentException("Unknown currency: " + currencyCode, e);
    }
  }
}
