package com.carloshrdz.demo.product.api;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String title,
        BigDecimal price,
        String description,
        String category,
        String image
) {
}
