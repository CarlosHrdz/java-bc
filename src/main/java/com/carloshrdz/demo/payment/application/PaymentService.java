package com.carloshrdz.demo.payment.application;

import com.carloshrdz.demo.order.application.OrderNotFoundException;
import com.carloshrdz.demo.order.domain.OrderEntity;
import com.carloshrdz.demo.order.domain.OrderRepository;
import com.carloshrdz.demo.order.domain.OrderStatus;
import com.carloshrdz.demo.payment.api.CreatePaymentRequest;
import com.carloshrdz.demo.payment.api.PaymentResponse;
import com.carloshrdz.demo.payment.domain.PaymentEntity;
import com.carloshrdz.demo.payment.domain.PaymentRepository;
import com.carloshrdz.demo.payment.domain.PaymentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PaymentResponse process(CreatePaymentRequest request) {
        OrderEntity order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new OrderNotFoundException(request.orderId()));

        if (!OrderStatus.CREATED.equals(order.getStatus())) {
            throw new InvalidPaymentException("Only orders in CREATED status can be paid");
        }

        String normalizedMethod = request.paymentMethod().trim().toLowerCase(Locale.ROOT);
        if (!"card".equals(normalizedMethod)) {
            throw new InvalidPaymentException("Only card payment method is supported in simulation");
        }

        PaymentStatus paymentStatus = simulateCardAuthorization(request.cardNumber());
        String transactionId = UUID.randomUUID().toString();
        String message = paymentStatus == PaymentStatus.APPROVED
                ? "Payment approved"
                : "Payment rejected by simulator";

        PaymentEntity payment = new PaymentEntity(
                order.getId(),
                normalizedMethod,
                paymentStatus,
                transactionId,
                message,
                Instant.now()
        );
        PaymentEntity savedPayment = paymentRepository.save(payment);

        if (paymentStatus == PaymentStatus.APPROVED) {
            order.updateStatus(OrderStatus.PAID);
        } else {
            order.updateStatus(OrderStatus.PAYMENT_REJECTED);
        }
        orderRepository.save(order);

        return toResponse(savedPayment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getByOrderId(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException(orderId);
        }

        return paymentRepository.findByOrderIdOrderByProcessedAtDesc(orderId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentStatus simulateCardAuthorization(String cardNumber) {
        int lastDigit = Character.getNumericValue(cardNumber.charAt(cardNumber.length() - 1));
        return lastDigit % 2 == 0 ? PaymentStatus.APPROVED : PaymentStatus.REJECTED;
    }

    private PaymentResponse toResponse(PaymentEntity payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getStatus().name(),
                payment.getTransactionId(),
                payment.getMessage(),
                payment.getProcessedAt()
        );
    }
}
