package com.example.demo.service;

import com.example.demo.model.Order;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order create(Order order);
    Order update(Long id, Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    List<Order> findByCustomerId(Long customerId);
    void delete(Long id);
    void deleteBatch(List<Long> ids);
}





