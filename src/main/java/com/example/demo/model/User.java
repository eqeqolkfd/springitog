package com.example.demo.model;

import com.example.demo.validation.OnCreate;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Имя пользователя обязательно", groups = OnCreate.class)
    @Column(unique = true, nullable = false, columnDefinition = "TEXT")
    private String username;

    @NotBlank(message = "Email обязателен", groups = OnCreate.class)
    @Email(message = "Некорректный email", groups = OnCreate.class)
    @Column(unique = true, nullable = false, columnDefinition = "TEXT")
    private String email;

    @NotBlank(message = "Пароль обязателен", groups = OnCreate.class)
    @Size(min = 8, message = "Пароль должен содержать минимум 8 символов", groups = OnCreate.class)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
            message = "Пароль должен содержать минимум одну заглавную букву, одну строчную букву, одну цифру и один специальный символ (@$!%*?&)", groups = OnCreate.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Role role = Role.USER;

    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;
}

