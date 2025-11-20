package com.example.demo.service.impl;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public OrderItem create(OrderItem orderItem) {
        orderItem.setId(null);
        
        if (orderItem.getOrder() != null && orderItem.getOrder().getId() != null) {
            Optional<Order> order = orderRepository.findById(orderItem.getOrder().getId());
            if (order.isPresent()) {
                orderItem.setOrder(order.get());
            }
        }
        
        if (orderItem.getProduct() != null && orderItem.getProduct().getId() != null) {
            Optional<Product> product = productRepository.findById(orderItem.getProduct().getId());
            if (product.isPresent()) {
                orderItem.setProduct(product.get());
                if (orderItem.getSubtotal() == null && product.get().getPrice() != null && orderItem.getQuantity() != null) {
                    orderItem.setSubtotal(product.get().getPrice() * orderItem.getQuantity());
                }
            }
        }
        
        return orderItemRepository.save(orderItem);
    }

    @Override
    @Transactional
    public OrderItem update(Long id, OrderItem orderItem) {
        orderItem.setId(id);
        if (orderItem.getSubtotal() == null && orderItem.getProduct() != null && 
            orderItem.getProduct().getPrice() != null && orderItem.getQuantity() != null) {
            orderItem.setSubtotal(orderItem.getProduct().getPrice() * orderItem.getQuantity());
        }
        return orderItemRepository.save(orderItem);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderItem> findById(Long id) {
        return orderItemRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findAll() {
        return orderItemRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> findByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        orderItemRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        orderItemRepository.deleteAllById(ids);
    }
}





