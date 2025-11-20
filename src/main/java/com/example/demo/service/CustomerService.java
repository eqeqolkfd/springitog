package com.example.demo.service;

import com.example.demo.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerService {
    Customer create(Customer customer);
    Customer update(Long id, Customer customer);
    Optional<Customer> findById(Long id);
    List<Customer> findAll();
    void delete(Long id);
    void deleteBatch(List<Long> ids);
    boolean hasOrders(Long customerId);
    Optional<Customer> findByEmail(String email);
}





