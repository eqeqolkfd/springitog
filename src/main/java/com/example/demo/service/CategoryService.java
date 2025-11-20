package com.example.demo.service;

import com.example.demo.model.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryService {
    Category create(Category category);
    Category update(Long id, Category category);
    Optional<Category> findById(Long id);
    List<Category> findAll();
    void delete(Long id);
    void deleteBatch(List<Long> ids);
    boolean hasProducts(Long categoryId);
}