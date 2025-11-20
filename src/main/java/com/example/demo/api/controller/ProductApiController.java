package com.example.demo.api.controller;

import com.example.demo.exception.ProductHasOrderItemsException;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductApiController {
    private final ProductService productService;

    @Operation(summary = "Получить все продукты", description = "Возвращает список всех продуктов")
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.findAll();
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Получить продукт по ID", description = "Возвращает продукт по указанному ID")
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @Parameter(description = "ID продукта", required = true)
            @PathVariable Long id) {
        Product product = productService.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ResponseEntity.ok(product);
    }

    @Operation(summary = "Создать новый продукт", description = "Создает новый продукт в базе данных")
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Parameter(description = "Данные продукта", required = true)
            @Valid @RequestBody Product product) {
        Product createdProduct = productService.create(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    @Operation(summary = "Обновить продукт", description = "Обновляет существующий продукт по ID")
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @Parameter(description = "ID продукта", required = true)
            @PathVariable Long id,
            @Parameter(description = "Обновленные данные продукта", required = true)
            @Valid @RequestBody Product product) {
        Product updatedProduct = productService.update(id, product);
        return ResponseEntity.ok(updatedProduct);
    }

    @Operation(summary = "Удалить продукт", description = "Удаляет продукт по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "ID продукта", required = true)
            @PathVariable Long id) {
        if (!productService.findById(id).isPresent()) {
            throw new ProductNotFoundException(id);
        }
        if (productService.hasOrderItems(id)) {
            throw new com.example.demo.exception.ProductHasOrderItemsException(id);
        }
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}







