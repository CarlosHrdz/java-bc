package com.carloshrdz.demo.payment.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    List<PaymentEntity> findByOrderIdOrderByProcessedAtDesc(Long orderId);
}
