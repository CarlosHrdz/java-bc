package com.carloshrdz.demo.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateOrderRequest(
        @NotNull @Positive Long clientId,
        @NotEmpty List<@Valid CreateOrderItemRequest> items
) {
}
