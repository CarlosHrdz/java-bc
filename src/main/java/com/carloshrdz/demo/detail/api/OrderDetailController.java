package com.carloshrdz.demo.detail.api;

import com.carloshrdz.demo.order.application.OrderService;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/details")
public class OrderDetailController {

    private final OrderService orderService;

    public OrderDetailController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/order/{orderId}")
    public List<OrderDetailResponse> getByOrderId(@PathVariable @Positive Long orderId) {
        return orderService.getDetailsByOrderId(orderId);
    }
}
