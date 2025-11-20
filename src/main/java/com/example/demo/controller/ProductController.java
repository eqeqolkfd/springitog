package com.example.demo.controller;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.*;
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
@RequestMapping("/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class ProductController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String listProducts(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "minPrice", required = false) Double minPrice,
            @RequestParam(value = "maxPrice", required = false) Double maxPrice,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id,asc") String sort,
            Model model) {

        ResponseEntity<List<Product>> response = restTemplate.exchange(
                API_BASE_URL + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Product>>() {}
        );
        List<Product> allProducts = response.getBody();

        if (allProducts != null) {
            List<Product> filtered = allProducts.stream()
                    .filter(p -> name == null || p.getName().toLowerCase().contains(name.toLowerCase()))
                    .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                    .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                    .filter(p -> categoryId == null || (p.getCategory() != null && p.getCategory().getId().equals(categoryId)))
                    .toList();

            String[] sortParams = sort.split(",");
            Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);
            String sortField = sortParams[0];
            filtered = filtered.stream()
                    .sorted((a, b) -> {
                        int result = 0;
                        switch (sortField) {
                            case "name":
                                result = a.getName().compareTo(b.getName());
                                break;
                            case "price":
                                result = a.getPrice().compareTo(b.getPrice());
                                break;
                            default:
                                result = a.getId().compareTo(b.getId());
                        }
                        return direction == Sort.Direction.ASC ? result : -result;
                    })
                    .toList();

            int start = page * size;
            int end = Math.min(start + size, filtered.size());
            List<Product> pageContent = start < filtered.size() ? filtered.subList(start, end) : List.of();
            
            Page<Product> productsPage = new PageImpl<>(pageContent, PageRequest.of(page, size), filtered.size());

            model.addAttribute("productsPage", productsPage);
        } else {
            model.addAttribute("productsPage", Page.empty());
        }

        ResponseEntity<List<Category>> categoriesResponse = restTemplate.exchange(
                API_BASE_URL + "/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Category>>() {}
        );
        model.addAttribute("categories", categoriesResponse.getBody());

        model.addAttribute("name", name);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sort", sort);

        return "products/list";
    }

    @GetMapping("/new")
    public String showProductForm(Model model) {
        model.addAttribute("product", new Product());
        
        ResponseEntity<List<Category>> response = restTemplate.exchange(
                API_BASE_URL + "/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Category>>() {}
        );
        model.addAttribute("categories", response.getBody());
        
        return "products/form";
    }

    @PostMapping
    public String createProduct(@Valid @ModelAttribute Product product, 
                               BindingResult bindingResult, 
                               Model model) {
        if (bindingResult.hasErrors()) {
            ResponseEntity<List<Category>> response = restTemplate.exchange(
                    API_BASE_URL + "/categories",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Category>>() {}
            );
            model.addAttribute("categories", response.getBody());
            return "products/form";
        }
        
        restTemplate.postForObject(API_BASE_URL + "/products", product, Product.class);
        return "redirect:/products";
    }

    @GetMapping("/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = restTemplate.getForObject(API_BASE_URL + "/products/" + id, Product.class);
        if (product != null) {
            model.addAttribute("product", product);
            
            ResponseEntity<List<Category>> response = restTemplate.exchange(
                    API_BASE_URL + "/categories",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Category>>() {}
            );
            model.addAttribute("categories", response.getBody());
        }
        return "products/form";
    }

    @PostMapping("/{id}")
    public String updateProduct(@PathVariable Long id, 
                               @Valid @ModelAttribute Product product, 
                               BindingResult bindingResult, 
                               Model model) {
        if (bindingResult.hasErrors()) {
            ResponseEntity<List<Category>> response = restTemplate.exchange(
                    API_BASE_URL + "/categories",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Category>>() {}
            );
            model.addAttribute("categories", response.getBody());
            return "products/form";
        }
        
        restTemplate.put(API_BASE_URL + "/products/" + id, product);
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, 
                               RedirectAttributes redirectAttributes) {
        try {
            restTemplate.delete(API_BASE_URL + "/products/" + id);
            redirectAttributes.addFlashAttribute("success", "Продукт успешно удален");
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            if (e.getStatusCode().value() == 400) {
                String errorMessage = e.getResponseBodyAsString();
                redirectAttributes.addFlashAttribute("error", 
                    errorMessage != null && !errorMessage.isEmpty() ? errorMessage : 
                    "Нельзя удалить продукт, так как он есть в заказах. Сначала удалите все заказы, содержащие этот продукт.");
            } else {
                redirectAttributes.addFlashAttribute("error", 
                    "Ошибка при удалении продукта: " + e.getMessage());
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Нельзя удалить продукт, так как он есть в заказах");
        }
        return "redirect:/products";
    }

    @PostMapping("/bulk-delete")
    public String bulkDeleteProducts(@RequestParam(required = false) List<Long> ids,
                                    RedirectAttributes redirectAttributes) {
        if (ids == null || ids.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", 
                "Не выбрано ни одного продукта для удаления");
            return "redirect:/products";
        }
        
        int deletedCount = 0;
        int errorCount = 0;
        for (Long id : ids) {
            try {
                restTemplate.delete(API_BASE_URL + "/products/" + id);
                deletedCount++;
            } catch (org.springframework.web.client.HttpClientErrorException e) {
                if (e.getStatusCode().value() == 400) {
                    errorCount++;
                }
            } catch (Exception e) {
                errorCount++;
            }
        }
        
        if (deletedCount == 0) {
            redirectAttributes.addFlashAttribute("error", 
                "Выбранные продукты нельзя удалить, так как они есть в заказах. Сначала удалите все заказы, содержащие эти продукты.");
        } else if (errorCount > 0) {
            redirectAttributes.addFlashAttribute("error", 
                "Удалено продуктов: " + deletedCount + ". Не удалось удалить " + errorCount + " продуктов, так как они есть в заказах.");
        } else {
            redirectAttributes.addFlashAttribute("success", 
                "Успешно удалено продуктов: " + deletedCount);
        }
        return "redirect:/products";
    }
}
