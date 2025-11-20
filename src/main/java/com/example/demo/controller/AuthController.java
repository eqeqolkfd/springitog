package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import com.example.demo.validation.OnCreate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Validated(OnCreate.class) User user, 
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            if (userService.existsByUsername(user.getUsername())) {
                bindingResult.rejectValue("username", "error.username", 
                    "Пользователь с таким именем уже существует");
                return "auth/register";
            }

            if (userService.existsByEmail(user.getEmail())) {
                bindingResult.rejectValue("email", "error.email", 
                    "Пользователь с таким email уже существует");
                return "auth/register";
            }

            userService.register(user);
            redirectAttributes.addFlashAttribute("success", 
                "Регистрация успешна! Вы можете войти в систему.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("error.registration", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }
}

