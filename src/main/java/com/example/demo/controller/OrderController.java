package com.example.demo.controller;

import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class OrderController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String listOrders(Model model) {
        ResponseEntity<List<Order>> response = restTemplate.exchange(
                API_BASE_URL + "/orders",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Order>>() {}
        );
        model.addAttribute("orders", response.getBody());
        return "orders/list";
    }

    @GetMapping("/new")
    public String showOrderForm(Model model) {
        model.addAttribute("order", Order.builder().build());
        
        ResponseEntity<List<Customer>> customersResponse = restTemplate.exchange(
                API_BASE_URL + "/customers",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Customer>>() {}
        );
        model.addAttribute("customers", customersResponse.getBody());
        
        return "orders/form";
    }

    @PostMapping
    public String createOrder(@Valid @ModelAttribute Order order,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            ResponseEntity<List<Customer>> customersResponse = restTemplate.exchange(
                    API_BASE_URL + "/customers",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Customer>>() {}
            );
            model.addAttribute("customers", customersResponse.getBody());
            return "orders/form";
        }
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDateTime.now());
        }
        
        restTemplate.postForObject(API_BASE_URL + "/orders", order, Order.class);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/edit")
    public String editOrder(@PathVariable Long id, Model model) {
        Order order = restTemplate.getForObject(API_BASE_URL + "/orders/" + id, Order.class);
        if (order != null) {
            model.addAttribute("order", order);
            
            ResponseEntity<List<Customer>> customersResponse = restTemplate.exchange(
                    API_BASE_URL + "/customers",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Customer>>() {}
            );
            model.addAttribute("customers", customersResponse.getBody());
        }
        return "orders/form";
    }

    @PostMapping("/{id}")
    public String updateOrder(@PathVariable Long id,
                             @Valid @ModelAttribute Order order,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            ResponseEntity<List<Customer>> customersResponse = restTemplate.exchange(
                    API_BASE_URL + "/customers",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Customer>>() {}
            );
            model.addAttribute("customers", customersResponse.getBody());
            return "orders/form";
        }
        
        restTemplate.put(API_BASE_URL + "/orders/" + id, order);
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        restTemplate.delete(API_BASE_URL + "/orders/" + id);
        redirectAttributes.addFlashAttribute("success", "Заказ удален");
        return "redirect:/orders";
    }
}
