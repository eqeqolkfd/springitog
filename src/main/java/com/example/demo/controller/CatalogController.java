package com.example.demo.controller;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Controller
@RequestMapping("/catalog")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
public class CatalogController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String catalog(
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            Model model) {
        
        ResponseEntity<List<Product>> productsResponse = restTemplate.exchange(
                API_BASE_URL + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Product>>() {}
        );
        List<Product> allProducts = productsResponse.getBody();

        if (allProducts != null) {
            List<Product> filtered = allProducts.stream()
                    .filter(p -> categoryId == null || (p.getCategory() != null && p.getCategory().getId().equals(categoryId)))
                    .toList();
            model.addAttribute("products", filtered);
        } else {
            model.addAttribute("products", List.of());
        }

        ResponseEntity<List<Category>> categoriesResponse = restTemplate.exchange(
                API_BASE_URL + "/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Category>>() {}
        );
        model.addAttribute("categories", categoriesResponse.getBody());
        model.addAttribute("selectedCategoryId", categoryId);

        return "catalog";
    }
}




