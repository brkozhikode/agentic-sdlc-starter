package com.example.payments.api;

import com.example.payments.application.PaymentService;
import com.example.payments.domain.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController {

  /** Visible ASCII, up to the length of the database column. */
  private static final String KEY_FORMAT = "[!-~]{1,255}";

  private final PaymentService service;

  PaymentController(PaymentService service) {
    this.service = service;
  }

  @PostMapping
  ResponseEntity<PaymentResponse> create(
      @RequestHeader("Idempotency-Key") @Pattern(regexp = KEY_FORMAT) String idempotencyKey,
      @Valid @RequestBody CreatePaymentRequest request) {
    var payment =
        service.create(
            idempotencyKey,
            request.debtorAccount(),
            request.creditorAccount(),
            Money.of(request.amount(), request.currency()));
    return ResponseEntity.created(URI.create("/api/v1/payments/" + payment.id()))
        .body(PaymentResponse.from(payment));
  }

  @GetMapping("/{id}")
  PaymentResponse get(@PathVariable UUID id) {
    return PaymentResponse.from(service.get(id));
  }
}
