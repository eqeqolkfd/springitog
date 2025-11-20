package com.example.demo.api.controller;

import com.example.demo.model.OrderItem;
import com.example.demo.service.OrderItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemApiController {
    private final OrderItemService orderItemService;

    @Operation(summary = "Получить все позиции заказов", description = "Возвращает список всех позиций заказов")
    @GetMapping
    public ResponseEntity<List<OrderItem>> getAllOrderItems() {
        List<OrderItem> orderItems = orderItemService.findAll();
        return ResponseEntity.ok(orderItems);
    }

    @Operation(summary = "Получить позицию заказа по ID", description = "Возвращает позицию заказа по указанному ID")
    @GetMapping("/{id}")
    public ResponseEntity<OrderItem> getOrderItemById(
            @Parameter(description = "ID позиции заказа", required = true)
            @PathVariable Long id) {
        return orderItemService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить позиции заказа", description = "Возвращает все позиции указанного заказа")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderItem>> getOrderItemsByOrderId(
            @Parameter(description = "ID заказа", required = true)
            @PathVariable Long orderId) {
        List<OrderItem> orderItems = orderItemService.findByOrderId(orderId);
        return ResponseEntity.ok(orderItems);
    }

    @Operation(summary = "Создать новую позицию заказа", description = "Создает новую позицию заказа в базе данных")
    @PostMapping
    public ResponseEntity<OrderItem> createOrderItem(
            @Parameter(description = "Данные позиции заказа", required = true)
            @Valid @RequestBody OrderItem orderItem) {
        OrderItem createdOrderItem = orderItemService.create(orderItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrderItem);
    }

    @Operation(summary = "Обновить позицию заказа", description = "Обновляет существующую позицию заказа по ID")
    @PutMapping("/{id}")
    public ResponseEntity<OrderItem> updateOrderItem(
            @Parameter(description = "ID позиции заказа", required = true)
            @PathVariable Long id,
            @Parameter(description = "Обновленные данные позиции заказа", required = true)
            @Valid @RequestBody OrderItem orderItem) {
        OrderItem updatedOrderItem = orderItemService.update(id, orderItem);
        return ResponseEntity.ok(updatedOrderItem);
    }

    @Operation(summary = "Удалить позицию заказа", description = "Удаляет позицию заказа по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderItem(
            @Parameter(description = "ID позиции заказа", required = true)
            @PathVariable Long id) {
        if (!orderItemService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        orderItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}





