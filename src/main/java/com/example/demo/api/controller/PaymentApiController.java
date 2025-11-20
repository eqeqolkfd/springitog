package com.example.demo.api.controller;

import com.example.demo.model.Payment;
import com.example.demo.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentApiController {
    private final PaymentService paymentService;

    @Operation(summary = "Получить все платежи", description = "Возвращает список всех платежей")
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        List<Payment> payments = paymentService.findAll();
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Получить платеж по ID", description = "Возвращает платеж по указанному ID")
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(
            @Parameter(description = "ID платежа", required = true)
            @PathVariable Long id) {
        return paymentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить платежи заказа", description = "Возвращает все платежи указанного заказа")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getPaymentsByOrderId(
            @Parameter(description = "ID заказа", required = true)
            @PathVariable Long orderId) {
        List<Payment> payments = paymentService.findByOrderId(orderId);
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Создать новый платеж", description = "Создает новый платеж в базе данных")
    @PostMapping
    public ResponseEntity<Payment> createPayment(
            @Parameter(description = "Данные платежа", required = true)
            @Valid @RequestBody Payment payment) {
        Payment createdPayment = paymentService.create(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPayment);
    }

    @Operation(summary = "Обновить платеж", description = "Обновляет существующий платеж по ID")
    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(
            @Parameter(description = "ID платежа", required = true)
            @PathVariable Long id,
            @Parameter(description = "Обновленные данные платежа", required = true)
            @Valid @RequestBody Payment payment) {
        Payment updatedPayment = paymentService.update(id, payment);
        return ResponseEntity.ok(updatedPayment);
    }

    @Operation(summary = "Удалить платеж", description = "Удаляет платеж по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(
            @Parameter(description = "ID платежа", required = true)
            @PathVariable Long id) {
        if (!paymentService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}





