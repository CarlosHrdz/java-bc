package com.carloshrdz.demo.order.application;

import com.carloshrdz.demo.client.application.ClientNotFoundException;
import com.carloshrdz.demo.client.domain.ClientRepository;
import com.carloshrdz.demo.detail.api.OrderDetailResponse;
import com.carloshrdz.demo.detail.domain.OrderDetailEntity;
import com.carloshrdz.demo.detail.domain.OrderDetailRepository;
import com.carloshrdz.demo.order.api.CreateOrderItemRequest;
import com.carloshrdz.demo.order.api.CreateOrderRequest;
import com.carloshrdz.demo.order.api.OrderResponse;
import com.carloshrdz.demo.order.domain.OrderEntity;
import com.carloshrdz.demo.order.domain.OrderRepository;
import com.carloshrdz.demo.order.domain.OrderStatus;
import com.carloshrdz.demo.product.api.ProductResponse;
import com.carloshrdz.demo.product.application.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ClientRepository clientRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository,
                        OrderDetailRepository orderDetailRepository,
                        ClientRepository clientRepository,
                        ProductService productService) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.clientRepository = clientRepository;
        this.productService = productService;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        validateClient(request.clientId());

        if (request.items() == null || request.items().isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }

        OrderEntity order = new OrderEntity(
                request.clientId(),
                BigDecimal.ZERO,
                OrderStatus.CREATED,
                Instant.now()
        );
        OrderEntity savedOrder = orderRepository.save(order);

        List<OrderDetailEntity> detailEntities = request.items()
                .stream()
                .map(item -> buildDetail(savedOrder.getId(), item))
                .toList();
        List<OrderDetailEntity> savedDetails = orderDetailRepository.saveAll(detailEntities);

        BigDecimal totalAmount = savedDetails.stream()
                .map(OrderDetailEntity::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        savedOrder.updateTotalAmount(totalAmount);
        OrderEntity persistedOrder = orderRepository.save(savedOrder);

        return toResponse(persistedOrder, savedDetails);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        List<OrderDetailEntity> details = orderDetailRepository.findByOrderId(order.getId());
        return toResponse(order, details);
    }

    @Transactional(readOnly = true)
    public List<OrderDetailResponse> getDetailsByOrderId(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException(orderId);
        }
        return orderDetailRepository.findByOrderId(orderId)
                .stream()
                .map(this::toDetailResponse)
                .toList();
    }

    private void validateClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ClientNotFoundException(clientId);
        }
    }

    private OrderDetailEntity buildDetail(Long orderId, CreateOrderItemRequest item) {
        ProductResponse product = productService.getProductById(item.productId());
        BigDecimal unitPrice = product.price();
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
        return new OrderDetailEntity(orderId, item.productId(), item.quantity(), unitPrice, lineTotal);
    }

    private OrderResponse toResponse(OrderEntity order, List<OrderDetailEntity> details) {
        List<OrderDetailResponse> detailResponses = details.stream()
                .map(this::toDetailResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getClientId(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getCreatedAt(),
                detailResponses
        );
    }

    private OrderDetailResponse toDetailResponse(OrderDetailEntity detail) {
        return new OrderDetailResponse(
                detail.getId(),
                detail.getOrderId(),
                detail.getProductId(),
                detail.getQuantity(),
                detail.getUnitPrice(),
                detail.getLineTotal()
        );
    }

}
