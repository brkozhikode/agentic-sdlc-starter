package com.example.payments.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.payments.application.PaymentService;
import com.example.payments.domain.InvalidPaymentException;
import com.example.payments.domain.Money;
import com.example.payments.domain.Payment;
import com.example.payments.domain.PaymentNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

  private static final UUID ID = UUID.fromString("7b0c2c1e-6f0f-4a55-9d0c-0b1f3a0d9c11");
  private static final Payment PAYMENT =
      Payment.receive(
          ID,
          "DEBTOR01",
          "CREDITOR01",
          Money.of(new BigDecimal("10.5"), "GBP"),
          Instant.parse("2026-01-02T03:04:05Z"));

  @Autowired private MockMvc mvc;
  @MockitoBean private PaymentService service;

  @Test
  void createsAPayment() throws Exception {
    when(service.create("key-1", "DEBTOR01", "CREDITOR01", PAYMENT.money())).thenReturn(PAYMENT);

    mvc.perform(
            post("/api/v1/payments")
                .header("Idempotency-Key", "key-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("10.50", "GBP")))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/v1/payments/" + ID))
        .andExpect(jsonPath("$.amount").value("10.50"))
        .andExpect(jsonPath("$.status").value("RECEIVED"));
  }

  @Test
  void rejectsAMalformedRequest() throws Exception {
    mvc.perform(
            post("/api/v1/payments")
                .header("Idempotency-Key", "key-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("-1", "GBP")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
    verifyNoInteractions(service);
  }

  @Test
  void explainsABrokenBusinessRule() throws Exception {
    mvc.perform(
            post("/api/v1/payments")
                .header("Idempotency-Key", "key-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("10.501", "GBP")))
        .andExpect(status().is(422))
        .andExpect(jsonPath("$.detail").value("GBP amounts allow at most 2 decimal places"));
  }

  @Test
  void requiresAnIdempotencyKey() throws Exception {
    mvc.perform(
            post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("10.50", "GBP")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Required header 'Idempotency-Key' is not present."));
    verifyNoInteractions(service);
  }

  @ParameterizedTest
  @MethodSource
  void rejectsAMalformedIdempotencyKey(String key) throws Exception {
    mvc.perform(
            post("/api/v1/payments")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("10.50", "GBP")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Validation failure"));
    verifyNoInteractions(service);
  }

  static Stream<String> rejectsAMalformedIdempotencyKey() {
    return Stream.of("", "two words", "k".repeat(256));
  }

  @Test
  void explainsAKeyThatWasUsedForADifferentPayment() throws Exception {
    when(service.create(any(), any(), any(), any()))
        .thenThrow(new InvalidPaymentException("Used for a different payment"));

    mvc.perform(
            post("/api/v1/payments")
                .header("Idempotency-Key", "key-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("10.50", "GBP")))
        .andExpect(status().is(422))
        .andExpect(jsonPath("$.detail").value("Used for a different payment"));
  }

  @Test
  void returnsAPayment() throws Exception {
    when(service.get(ID)).thenReturn(PAYMENT);

    mvc.perform(get("/api/v1/payments/{id}", ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(ID.toString()));
  }

  @Test
  void returnsNotFoundForAnUnknownPayment() throws Exception {
    when(service.get(any())).thenThrow(new PaymentNotFoundException(ID));

    mvc.perform(get("/api/v1/payments/{id}", ID))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").value("Payment " + ID + " was not found"));
  }

  private static String body(String amount, String currency) {
    return """
    {"debtorAccount":"DEBTOR01","creditorAccount":"CREDITOR01","amount":"%s","currency":"%s"}
    """
        .formatted(amount, currency);
  }
}
