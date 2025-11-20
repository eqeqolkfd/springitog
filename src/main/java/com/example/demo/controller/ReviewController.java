package com.example.demo.controller;

import com.example.demo.model.Customer;
import com.example.demo.model.Product;
import com.example.demo.model.Review;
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
@RequestMapping("/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class ReviewController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String listReviews(@RequestParam(value = "productId", required = false) Long productId,
                              @RequestParam(value = "customerId", required = false) Long customerId,
                              Model model) {
        List<Review> reviews = fetchReviews();
        if (reviews != null) {
            reviews = reviews.stream()
                    .filter(review -> productId == null || (review.getProduct() != null && Objects.equals(review.getProduct().getId(), productId)))
                    .filter(review -> customerId == null || (review.getCustomer() != null && Objects.equals(review.getCustomer().getId(), customerId)))
                    .collect(Collectors.toList());
        }

        model.addAttribute("reviews", reviews);
        model.addAttribute("products", fetchProducts());
        model.addAttribute("customers", fetchCustomers());
        model.addAttribute("selectedProductId", productId);
        model.addAttribute("selectedCustomerId", customerId);
        return "reviews/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Review review = new Review();
        review.setProduct(new Product());
        review.setCustomer(new Customer());
        review.setReviewDate(LocalDateTime.now());

        model.addAttribute("review", review);
        populateReferenceData(model);
        return "reviews/form";
    }

    @PostMapping
    public String createReview(@Valid @ModelAttribute("review") Review review,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        validateRelations(review, bindingResult);
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "reviews/form";
        }

        restTemplate.postForObject(API_BASE_URL + "/reviews", review, Review.class);
        redirectAttributes.addFlashAttribute("success", "Отзыв добавлен");
        return "redirect:/reviews";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Review review = restTemplate.getForObject(API_BASE_URL + "/reviews/" + id, Review.class);
        if (review == null) {
            return "redirect:/reviews";
        }
        if (review.getProduct() == null) {
            review.setProduct(new Product());
        }
        if (review.getCustomer() == null) {
            review.setCustomer(new Customer());
        }
        if (review.getReviewDate() == null) {
            review.setReviewDate(LocalDateTime.now());
        }

        model.addAttribute("review", review);
        populateReferenceData(model);
        return "reviews/form";
    }

    @PostMapping("/{id}")
    public String updateReview(@PathVariable Long id,
                               @Valid @ModelAttribute("review") Review review,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        validateRelations(review, bindingResult);
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "reviews/form";
        }

        restTemplate.put(API_BASE_URL + "/reviews/" + id, review);
        redirectAttributes.addFlashAttribute("success", "Отзыв обновлен");
        return "redirect:/reviews";
    }

    @PostMapping("/{id}/delete")
    public String deleteReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        restTemplate.delete(API_BASE_URL + "/reviews/" + id);
        redirectAttributes.addFlashAttribute("success", "Отзыв удален");
        return "redirect:/reviews";
    }

    private List<Review> fetchReviews() {
        ResponseEntity<List<Review>> response = restTemplate.exchange(
                API_BASE_URL + "/reviews",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Review>>() {
                }
        );
        return response.getBody();
    }

    private List<Product> fetchProducts() {
        ResponseEntity<List<Product>> response = restTemplate.exchange(
                API_BASE_URL + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Product>>() {
                }
        );
        return response.getBody();
    }

    private List<Customer> fetchCustomers() {
        ResponseEntity<List<Customer>> response = restTemplate.exchange(
                API_BASE_URL + "/customers",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Customer>>() {
                }
        );
        return response.getBody();
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("products", fetchProducts());
        model.addAttribute("customers", fetchCustomers());
    }

    private void validateRelations(Review review, BindingResult bindingResult) {
        if (review.getProduct() == null || review.getProduct().getId() == null) {
            bindingResult.rejectValue("product", "product.required", "Выберите продукт");
        }
        if (review.getCustomer() == null || review.getCustomer().getId() == null) {
            bindingResult.rejectValue("customer", "customer.required", "Выберите клиента");
        }
    }
}

