package com.example.demo.service.impl;

import com.example.demo.model.Customer;
import com.example.demo.model.Product;
import com.example.demo.model.Review;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public Review create(Review review) {
        review.setId(null);
        if (review.getReviewDate() == null) {
            review.setReviewDate(LocalDateTime.now());
        }
        
        if (review.getProduct() != null && review.getProduct().getId() != null) {
            Optional<Product> product = productRepository.findById(review.getProduct().getId());
            if (product.isPresent()) {
                review.setProduct(product.get());
            }
        }
        
        if (review.getCustomer() != null && review.getCustomer().getId() != null) {
            Optional<Customer> customer = customerRepository.findById(review.getCustomer().getId());
            if (customer.isPresent()) {
                review.setCustomer(customer.get());
            }
        }
        
        return reviewRepository.save(review);
    }

    @Override
    @Transactional
    public Review update(Long id, Review review) {
        review.setId(id);
        return reviewRepository.save(review);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> findByProductId(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> findByCustomerId(Long customerId) {
        return reviewRepository.findByCustomerId(customerId);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        reviewRepository.deleteById(id);
    }
}





