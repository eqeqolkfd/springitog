package com.example.demo.service;

import com.example.demo.model.Review;
import java.util.List;
import java.util.Optional;

public interface ReviewService {
    Review create(Review review);
    Review update(Long id, Review review);
    Optional<Review> findById(Long id);
    List<Review> findAll();
    List<Review> findByProductId(Long productId);
    List<Review> findByCustomerId(Long customerId);
    void delete(Long id);
}





