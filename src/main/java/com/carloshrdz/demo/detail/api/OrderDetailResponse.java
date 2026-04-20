package com.carloshrdz.demo.detail.api;

import java.math.BigDecimal;

public record OrderDetailResponse(
        Long id,
        Long orderId,
        Long productId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
