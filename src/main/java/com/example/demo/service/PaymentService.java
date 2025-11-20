package com.example.demo.service;

import com.example.demo.model.Payment;
import java.util.List;
import java.util.Optional;

public interface PaymentService {
    Payment create(Payment payment);
    Payment update(Long id, Payment payment);
    Optional<Payment> findById(Long id);
    List<Payment> findAll();
    List<Payment> findByOrderId(Long orderId);
    void delete(Long id);
    void deleteBatch(List<Long> ids);
}





