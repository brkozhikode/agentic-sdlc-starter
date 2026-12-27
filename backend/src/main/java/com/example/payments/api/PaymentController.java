package com.example.payments.api;

import com.example.payments.application.PaymentService;
import com.example.payments.domain.Money;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController {

  private final PaymentService service;

  PaymentController(PaymentService service) {
    this.service = service;
  }

  @PostMapping
  ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
    var payment =
        service.create(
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
