package com.carloshrdz.demo.payment.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CreatePaymentRequest(
        @NotNull @Positive Long orderId,
        @NotBlank String paymentMethod,
        @NotBlank @Pattern(regexp = "\\d{16}") String cardNumber
) {
}
