package com.example.demo.api.controller;

import com.example.demo.model.Review;
import com.example.demo.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewApiController {
    private final ReviewService reviewService;

    @Operation(summary = "Получить все отзывы", description = "Возвращает список всех отзывов")
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = reviewService.findAll();
        return ResponseEntity.ok(reviews);
    }

    @Operation(summary = "Получить отзыв по ID", description = "Возвращает отзыв по указанному ID")
    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(
            @Parameter(description = "ID отзыва", required = true)
            @PathVariable Long id) {
        return reviewService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить отзывы продукта", description = "Возвращает все отзывы указанного продукта")
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Review>> getReviewsByProductId(
            @Parameter(description = "ID продукта", required = true)
            @PathVariable Long productId) {
        List<Review> reviews = reviewService.findByProductId(productId);
        return ResponseEntity.ok(reviews);
    }

    @Operation(summary = "Получить отзывы клиента", description = "Возвращает все отзывы указанного клиента")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Review>> getReviewsByCustomerId(
            @Parameter(description = "ID клиента", required = true)
            @PathVariable Long customerId) {
        List<Review> reviews = reviewService.findByCustomerId(customerId);
        return ResponseEntity.ok(reviews);
    }

    @Operation(summary = "Создать новый отзыв", description = "Создает новый отзыв в базе данных")
    @PostMapping
    public ResponseEntity<Review> createReview(
            @Parameter(description = "Данные отзыва", required = true)
            @Valid @RequestBody Review review) {
        Review createdReview = reviewService.create(review);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    @Operation(summary = "Обновить отзыв", description = "Обновляет существующий отзыв по ID")
    @PutMapping("/{id}")
    public ResponseEntity<Review> updateReview(
            @Parameter(description = "ID отзыва", required = true)
            @PathVariable Long id,
            @Parameter(description = "Обновленные данные отзыва", required = true)
            @Valid @RequestBody Review review) {
        Review updatedReview = reviewService.update(id, review);
        return ResponseEntity.ok(updatedReview);
    }

    @Operation(summary = "Удалить отзыв", description = "Удаляет отзыв по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(
            @Parameter(description = "ID отзыва", required = true)
            @PathVariable Long id) {
        if (!reviewService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}





