package com.example.payments.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.payments.domain.Money;
import com.example.payments.domain.Payment;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Real transactions on every supported engine, because each one locks differently. */
@SpringBootTest
abstract class SimultaneousPaymentsContract {

  private static final int REQUESTS = 8;

  @Autowired private PaymentService service;
  @Autowired private JdbcClient jdbc;

  @RepeatedTest(10)
  void storesOnePaymentForIdenticalRequestsAtTheSameTime() throws Exception {
    var key = UUID.randomUUID().toString();
    var debtor = "D" + key.replace("-", "").toUpperCase();
    var start = new CyclicBarrier(REQUESTS);
    var results = new ArrayList<Future<Payment>>();

    try (var threads = Executors.newFixedThreadPool(REQUESTS)) {
      for (int i = 0; i < REQUESTS; i++) {
        results.add(
            threads.submit(
                () -> {
                  start.await();
                  return service.create(key, debtor, "CREDITOR01", Money.of(BigDecimal.TEN, "GBP"));
                }));
      }
    }

    var original = results.getFirst().get();
    for (var result : results) {
      assertThat(result.get()).isEqualTo(original);
    }
    var stored =
        jdbc.sql("select count(*) from payment where debtor_account = :debtor")
            .param("debtor", debtor)
            .query(Integer.class)
            .single();
    assertThat(stored).isEqualTo(1);
  }
}
