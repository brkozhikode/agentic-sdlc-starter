package com.example.payments.infrastructure;

import com.example.payments.domain.IdempotencyKeyTakenException;
import com.example.payments.domain.Money;
import com.example.payments.domain.Payment;
import com.example.payments.domain.PaymentRepository;
import com.example.payments.domain.PaymentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** SQL here must run unchanged on Postgres, Oracle and SQL Server. */
@Repository
class JdbcPaymentRepository implements PaymentRepository {

  private final JdbcClient jdbc;

  JdbcPaymentRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public void add(Payment payment, String idempotencyKey) {
    jdbc.sql(
            """
            insert into payment
              (id, debtor_account, creditor_account, amount, currency, status, created_at)
            values
              (:id, :debtorAccount, :creditorAccount, :amount, :currency, :status, :createdAt)
            """)
        .param("id", payment.id().toString())
        .param("debtorAccount", payment.debtorAccount())
        .param("creditorAccount", payment.creditorAccount())
        .param("amount", payment.money().amount())
        .param("currency", payment.money().currency().getCurrencyCode())
        .param("status", payment.status().name())
        .param("createdAt", OffsetDateTime.ofInstant(payment.createdAt(), ZoneOffset.UTC))
        .update();
    try {
      jdbc.sql(
              """
              insert into payment_idempotency_key (idempotency_key, payment_id)
              values (:idempotencyKey, :paymentId)
              """)
          .param("idempotencyKey", idempotencyKey)
          .param("paymentId", payment.id().toString())
          .update();
    } catch (DuplicateKeyException e) {
      throw new IdempotencyKeyTakenException(e);
    }
  }

  @Override
  public Optional<Payment> findById(UUID id) {
    return jdbc.sql(
            """
            select id, debtor_account, creditor_account, amount, currency, status, created_at
            from payment
            where id = :id
            """)
        .param("id", id.toString())
        .query(JdbcPaymentRepository::toPayment)
        .optional();
  }

  @Override
  public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
    return jdbc.sql(
            """
            select p.id, p.debtor_account, p.creditor_account, p.amount, p.currency, p.status,
              p.created_at
            from payment p
            join payment_idempotency_key k on k.payment_id = p.id
            where k.idempotency_key = :idempotencyKey
            """)
        .param("idempotencyKey", idempotencyKey)
        .query(JdbcPaymentRepository::toPayment)
        .optional();
  }

  private static Payment toPayment(ResultSet rs, int rowNumber) throws SQLException {
    return new Payment(
        UUID.fromString(rs.getString("id")),
        rs.getString("debtor_account"),
        rs.getString("creditor_account"),
        Money.of(rs.getBigDecimal("amount"), rs.getString("currency")),
        PaymentStatus.valueOf(rs.getString("status")),
        rs.getObject("created_at", OffsetDateTime.class).toInstant());
  }
}
