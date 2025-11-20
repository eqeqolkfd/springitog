package com.example.demo.api.controller;

import com.example.demo.exception.CategoryHasProductsException;
import com.example.demo.exception.CategoryNotFoundException;
import com.example.demo.model.Category;
import com.example.demo.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryApiController {
    private final CategoryService categoryService;

    @Operation(summary = "Получить все категории", description = "Возвращает список всех категорий")
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.findAll();
        return ResponseEntity.ok(categories);
    }

    @Operation(summary = "Получить категорию по ID", description = "Возвращает категорию по указанному ID")
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(
            @Parameter(description = "ID категории", required = true)
            @PathVariable Long id) {
        Category category = categoryService.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
        return ResponseEntity.ok(category);
    }

    @Operation(summary = "Создать новую категорию", description = "Создает новую категорию в базе данных")
    @PostMapping
    public ResponseEntity<Category> createCategory(
            @Parameter(description = "Данные категории", required = true)
            @Valid @RequestBody Category category) {
        Category createdCategory = categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @Operation(summary = "Обновить категорию", description = "Обновляет существующую категорию по ID")
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @Parameter(description = "ID категории", required = true)
            @PathVariable Long id,
            @Parameter(description = "Обновленные данные категории", required = true)
            @Valid @RequestBody Category category) {
        Category updatedCategory = categoryService.update(id, category);
        return ResponseEntity.ok(updatedCategory);
    }

    @Operation(summary = "Удалить категорию", description = "Удаляет категорию по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "ID категории", required = true)
            @PathVariable Long id) {
        if (!categoryService.findById(id).isPresent()) {
            throw new CategoryNotFoundException(id);
        }
        if (categoryService.hasProducts(id)) {
            throw new com.example.demo.exception.CategoryHasProductsException(id);
        }
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}







