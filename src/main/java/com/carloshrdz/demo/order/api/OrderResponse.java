package com.carloshrdz.demo.order.api;

import com.carloshrdz.demo.detail.api.OrderDetailResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long clientId,
        BigDecimal totalAmount,
        String status,
        Instant createdAt,
        List<OrderDetailResponse> details
) {
}
