package com.example.payments.infrastructure;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.oracle.OracleContainer;

@Tag("oracle")
@JdbcTest
@Import(JdbcPaymentRepository.class)
@Testcontainers
class OraclePaymentRepositoryIT extends PaymentRepositoryContract {

  @Container @ServiceConnection
  static final OracleContainer DATABASE =
      new OracleContainer("gvenzl/oracle-free:23-slim-faststart");
}
