package com.example.demo.controller;

import com.example.demo.model.Customer;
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

import java.util.List;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class CustomerController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String listCustomers(Model model) {
        ResponseEntity<List<Customer>> response = restTemplate.exchange(
                API_BASE_URL + "/customers",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Customer>>() {}
        );
        model.addAttribute("customers", response.getBody());
        return "customers/list";
    }

    @GetMapping("/new")
    public String showCustomerForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customers/form";
    }

    @PostMapping
    public String createCustomer(@Valid @ModelAttribute Customer customer,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "customers/form";
        }
        
        restTemplate.postForObject(API_BASE_URL + "/customers", customer, Customer.class);
        return "redirect:/customers";
    }

    @GetMapping("/{id}/edit")
    public String editCustomer(@PathVariable Long id, Model model) {
        Customer customer = restTemplate.getForObject(API_BASE_URL + "/customers/" + id, Customer.class);
        if (customer != null) {
            model.addAttribute("customer", customer);
        }
        return "customers/form";
    }

    @PostMapping("/{id}")
    public String updateCustomer(@PathVariable Long id,
                                @Valid @ModelAttribute Customer customer,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "customers/form";
        }
        
        restTemplate.put(API_BASE_URL + "/customers/" + id, customer);
        return "redirect:/customers";
    }

    @PostMapping("/{id}/delete")
    public String deleteCustomer(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            restTemplate.delete(API_BASE_URL + "/customers/" + id);
            redirectAttributes.addFlashAttribute("success", "Клиент удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Нельзя удалить клиента, так как у него есть заказы");
        }
        return "redirect:/customers";
    }
}
