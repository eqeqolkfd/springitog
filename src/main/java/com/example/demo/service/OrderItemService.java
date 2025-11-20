package com.example.demo.service;

import com.example.demo.model.OrderItem;
import java.util.List;
import java.util.Optional;

public interface OrderItemService {
    OrderItem create(OrderItem orderItem);
    OrderItem update(Long id, OrderItem orderItem);
    Optional<OrderItem> findById(Long id);
    List<OrderItem> findAll();
    List<OrderItem> findByOrderId(Long orderId);
    void delete(Long id);
    void deleteBatch(List<Long> ids);
}





