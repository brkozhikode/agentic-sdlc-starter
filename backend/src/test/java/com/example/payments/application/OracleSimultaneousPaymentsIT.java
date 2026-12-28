package com.example.payments.application;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.oracle.OracleContainer;

@Tag("oracle")
@Testcontainers
class OracleSimultaneousPaymentsIT extends SimultaneousPaymentsContract {

  @Container @ServiceConnection
  static final OracleContainer DATABASE =
      new OracleContainer("gvenzl/oracle-free:23-slim-faststart");
}
