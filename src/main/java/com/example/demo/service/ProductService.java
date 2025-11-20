package com.example.demo.service;

import com.example.demo.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProductService {
    Product create(Product product);
    Product update(Long id, Product product);
    Optional<Product> findById(Long id);
    List<Product> findAll();
    Page<Product> findAll(Pageable pageable);
    Page<Product> search(String name, Double minPrice, Double maxPrice, Long categoryId, Pageable pageable);
    void delete(Long id);
    void deleteBatch(List<Long> ids);
    boolean hasOrderItems(Long productId);
}