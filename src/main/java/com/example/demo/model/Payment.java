package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Сумма платежа обязательна")
    @Positive(message = "Сумма платежа должна быть положительной")
    private Double amount;

    @Column(columnDefinition = "TEXT")
    private String paymentMethod;

    private LocalDateTime paymentDate;

    @Column(columnDefinition = "TEXT")
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @NotNull(message = "Заказ обязателен")
    private Order order;
}

