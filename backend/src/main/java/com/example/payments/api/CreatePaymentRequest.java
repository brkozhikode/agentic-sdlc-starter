package com.example.payments.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreatePaymentRequest(
    @NotBlank String debtorAccount,
    @NotBlank String creditorAccount,
    @NotNull @Positive BigDecimal amount,
    @NotNull @Pattern(regexp = "[A-Z]{3}") String currency) {}
