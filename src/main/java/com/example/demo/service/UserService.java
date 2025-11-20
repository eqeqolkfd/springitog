package com.example.demo.service;

import com.example.demo.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User register(User user);
    User update(Long id, User user);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    void delete(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}


