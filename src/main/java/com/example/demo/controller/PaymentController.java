package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.model.Payment;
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
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class PaymentController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";
    private static final List<String> STATUSES = List.of("PENDING", "PAID", "FAILED", "REFUNDED");

    @GetMapping
    public String listPayments(@RequestParam(value = "orderId", required = false) Long orderId,
                               @RequestParam(value = "status", required = false) String status,
                               Model model) {
        List<Payment> payments = fetchPayments();
        if (payments != null) {
            payments = payments.stream()
                    .filter(payment -> orderId == null || (payment.getOrder() != null && Objects.equals(payment.getOrder().getId(), orderId)))
                    .filter(payment -> status == null || status.isBlank() ||
                            (payment.getStatus() != null && payment.getStatus().equalsIgnoreCase(status)))
                    .collect(Collectors.toList());
        }

        model.addAttribute("payments", payments);
        model.addAttribute("orders", fetchOrders());
        model.addAttribute("selectedOrderId", orderId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", STATUSES);
        return "payments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Payment payment = new Payment();
        payment.setOrder(new Order());
        payment.setPaymentDate(LocalDateTime.now());

        model.addAttribute("payment", payment);
        populateReferenceData(model);
        return "payments/form";
    }

    @PostMapping
    public String createPayment(@Valid @ModelAttribute("payment") Payment payment,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        validateOrder(payment, bindingResult);
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "payments/form";
        }

        restTemplate.postForObject(API_BASE_URL + "/payments", payment, Payment.class);
        redirectAttributes.addFlashAttribute("success", "Платеж добавлен");
        return "redirect:/payments";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Payment payment = restTemplate.getForObject(API_BASE_URL + "/payments/" + id, Payment.class);
        if (payment == null) {
            return "redirect:/payments";
        }
        if (payment.getOrder() == null) {
            payment.setOrder(new Order());
        }
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }

        model.addAttribute("payment", payment);
        populateReferenceData(model);
        return "payments/form";
    }

    @PostMapping("/{id}")
    public String updatePayment(@PathVariable Long id,
                                @Valid @ModelAttribute("payment") Payment payment,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        validateOrder(payment, bindingResult);
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "payments/form";
        }

        restTemplate.put(API_BASE_URL + "/payments/" + id, payment);
        redirectAttributes.addFlashAttribute("success", "Платеж обновлен");
        return "redirect:/payments";
    }

    @PostMapping("/{id}/delete")
    public String deletePayment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        restTemplate.delete(API_BASE_URL + "/payments/" + id);
        redirectAttributes.addFlashAttribute("success", "Платеж удален");
        return "redirect:/payments";
    }

    private List<Payment> fetchPayments() {
        ResponseEntity<List<Payment>> response = restTemplate.exchange(
                API_BASE_URL + "/payments",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Payment>>() {
                }
        );
        return response.getBody();
    }

    private List<Order> fetchOrders() {
        ResponseEntity<List<Order>> response = restTemplate.exchange(
                API_BASE_URL + "/orders",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Order>>() {
                }
        );
        return response.getBody();
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("orders", fetchOrders());
        model.addAttribute("statuses", STATUSES);
    }

    private void validateOrder(Payment payment, BindingResult bindingResult) {
        if (payment.getOrder() == null || payment.getOrder().getId() == null) {
            bindingResult.rejectValue("order", "order.required", "Выберите заказ");
        }
    }
}

