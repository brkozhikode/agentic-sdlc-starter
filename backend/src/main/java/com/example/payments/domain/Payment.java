package com.example.payments.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record Payment(
    UUID id,
    String debtorAccount,
    String creditorAccount,
    Money money,
    PaymentStatus status,
    Instant createdAt) {

  private static final Pattern ACCOUNT = Pattern.compile("[A-Z0-9]{5,34}");

  public Payment {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(money, "money");
    Objects.requireNonNull(status, "status");
    Objects.requireNonNull(createdAt, "createdAt");
    requireAccount("Debtor", debtorAccount);
    requireAccount("Creditor", creditorAccount);
    if (debtorAccount.equals(creditorAccount)) {
      throw new InvalidPaymentException("Debtor and creditor accounts must differ");
    }
  }

  public static Payment receive(
      UUID id, String debtorAccount, String creditorAccount, Money money, Instant now) {
    return new Payment(id, debtorAccount, creditorAccount, money, PaymentStatus.RECEIVED, now);
  }

  /** True if both payments ask to move the same money between the same accounts. */
  public boolean hasSameInstruction(Payment other) {
    return debtorAccount.equals(other.debtorAccount)
        && creditorAccount.equals(other.creditorAccount)
        && money.equals(other.money);
  }

  private static void requireAccount(String role, String account) {
    if (account == null || !ACCOUNT.matcher(account).matches()) {
      throw new InvalidPaymentException(role + " account is not valid");
    }
  }
}
