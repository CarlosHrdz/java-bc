package com.carloshrdz.demo.payment.api;

import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        String status,
        String transactionId,
        String message,
        Instant processedAt
) {
}
