package com.example.demo.api.controller;

import com.example.demo.model.Customer;
import com.example.demo.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerApiController {
    private final CustomerService customerService;

    @Operation(summary = "Получить всех клиентов", description = "Возвращает список всех клиентов")
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.findAll());
    }

    @Operation(summary = "Найти клиента по email", description = "Возвращает клиента по email, если он существует")
    @GetMapping("/search")
    public ResponseEntity<Customer> getCustomerByEmail(
            @Parameter(description = "Email клиента", required = true)
            @RequestParam String email) {
        return customerService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить клиента по ID", description = "Возвращает клиента по указанному ID")
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(
            @Parameter(description = "ID клиента", required = true)
            @PathVariable Long id) {
        return customerService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Создать нового клиента", description = "Создает нового клиента в базе данных")
    @PostMapping
    public ResponseEntity<Customer> createCustomer(
            @Parameter(description = "Данные клиента", required = true)
            @Valid @RequestBody Customer customer) {
        Customer createdCustomer = customerService.create(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
    }

    @Operation(summary = "Обновить клиента", description = "Обновляет существующего клиента по ID")
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @Parameter(description = "ID клиента", required = true)
            @PathVariable Long id,
            @Parameter(description = "Обновленные данные клиента", required = true)
            @Valid @RequestBody Customer customer) {
        Customer updatedCustomer = customerService.update(id, customer);
        return ResponseEntity.ok(updatedCustomer);
    }

    @Operation(summary = "Удалить клиента", description = "Удаляет клиента по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @Parameter(description = "ID клиента", required = true)
            @PathVariable Long id) {
        if (!customerService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        if (customerService.hasOrders(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

