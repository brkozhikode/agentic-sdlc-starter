package com.example.payments.infrastructure;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

@Tag("sqlserver")
@JdbcTest
@Import(JdbcPaymentRepository.class)
@Testcontainers
class SqlServerPaymentRepositoryIT extends PaymentRepositoryContract {

  @Container @ServiceConnection
  static final MSSQLServerContainer DATABASE =
      new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();
}
