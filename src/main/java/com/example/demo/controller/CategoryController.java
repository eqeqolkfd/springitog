package com.example.demo.controller;

import com.example.demo.model.Category;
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
@RequestMapping("/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class CategoryController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String listCategories(Model model) {
        ResponseEntity<List<Category>> response = restTemplate.exchange(
                API_BASE_URL + "/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Category>>() {}
        );
        model.addAttribute("categories", response.getBody());
        return "categories/list";
    }

    @GetMapping("/new")
    public String showCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping
    public String createCategory(@Valid @ModelAttribute Category category,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        
        restTemplate.postForObject(API_BASE_URL + "/categories", category, Category.class);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {
        Category category = restTemplate.getForObject(API_BASE_URL + "/categories/" + id, Category.class);
        if (category != null) {
            model.addAttribute("category", category);
        }
        return "categories/form";
    }

    @PostMapping("/{id}")
    public String updateCategory(@PathVariable Long id, 
                                @Valid @ModelAttribute Category category, 
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        
        restTemplate.put(API_BASE_URL + "/categories/" + id, category);
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id, 
                                RedirectAttributes redirectAttributes) {
        try {
            restTemplate.delete(API_BASE_URL + "/categories/" + id);
            redirectAttributes.addFlashAttribute("success", "Категория успешно удалена");
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            if (e.getStatusCode().value() == 400) {
                redirectAttributes.addFlashAttribute("error", 
                    "Нельзя удалить категорию, так как в ней есть продукты. Сначала удалите или переместите все продукты из этой категории.");
            } else {
                redirectAttributes.addFlashAttribute("error", 
                    "Ошибка при удалении категории: " + e.getMessage());
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Нельзя удалить категорию, так как в ней есть продукты");
        }
        return "redirect:/categories";
    }

    @PostMapping("/bulk-delete")
    public String bulkDeleteCategories(@RequestParam(required = false) List<Long> ids,
                                      RedirectAttributes redirectAttributes) {
        if (ids == null || ids.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", 
                "Не выбрано ни одной категории для удаления");
            return "redirect:/categories";
        }
        
        int deletedCount = 0;
        int errorCount = 0;
        for (Long id : ids) {
            try {
                restTemplate.delete(API_BASE_URL + "/categories/" + id);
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
                "Выбранные категории нельзя удалить, так как в них есть продукты. Сначала удалите или переместите все продукты из этих категорий.");
        } else if (errorCount > 0) {
            redirectAttributes.addFlashAttribute("error", 
                "Удалено категорий: " + deletedCount + ". Не удалось удалить " + errorCount + " категорий, так как в них есть продукты.");
        } else {
            redirectAttributes.addFlashAttribute("success", 
                "Успешно удалено категорий: " + deletedCount);
        }
        return "redirect:/categories";
    }
}
