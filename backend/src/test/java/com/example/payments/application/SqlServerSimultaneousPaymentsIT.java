package com.example.payments.application;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

@Tag("sqlserver")
@Testcontainers
class SqlServerSimultaneousPaymentsIT extends SimultaneousPaymentsContract {

  @Container @ServiceConnection
  static final MSSQLServerContainer DATABASE =
      new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest").acceptLicense();
}
