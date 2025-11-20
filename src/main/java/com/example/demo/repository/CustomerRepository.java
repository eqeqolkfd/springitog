package com.example.demo.repository;

import com.example.demo.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByEmailContainingIgnoreCase(String email);
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
    Optional<Customer> findByEmailIgnoreCase(String email);
}