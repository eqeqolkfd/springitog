package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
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
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/order-items")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class OrderItemController {
    private final RestTemplate restTemplate;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping
    public String listOrderItems(@RequestParam(value = "orderId", required = false) Long orderId,
                                 @RequestParam(value = "productId", required = false) Long productId,
                                 Model model) {
        List<OrderItem> orderItems = fetchOrderItems();
        if (orderItems != null) {
            orderItems = orderItems.stream()
                    .filter(item -> orderId == null || (item.getOrder() != null && Objects.equals(item.getOrder().getId(), orderId)))
                    .filter(item -> productId == null || (item.getProduct() != null && Objects.equals(item.getProduct().getId(), productId)))
                    .collect(Collectors.toList());
        }

        model.addAttribute("orderItems", orderItems);
        model.addAttribute("orders", fetchOrders());
        model.addAttribute("products", fetchProducts());
        model.addAttribute("selectedOrderId", orderId);
        model.addAttribute("selectedProductId", productId);
        return "order-items/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(new Order());
        orderItem.setProduct(new Product());

        model.addAttribute("orderItem", orderItem);
        populateReferenceData(model);
        return "order-items/form";
    }

    @PostMapping
    public String createOrderItem(@Valid @ModelAttribute("orderItem") OrderItem orderItem,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        validateRelations(orderItem, bindingResult);
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "order-items/form";
        }

        restTemplate.postForObject(API_BASE_URL + "/order-items", orderItem, OrderItem.class);
        redirectAttributes.addFlashAttribute("success", "Позиция заказа добавлена");
        return "redirect:/order-items";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        OrderItem orderItem = restTemplate.getForObject(API_BASE_URL + "/order-items/" + id, OrderItem.class);
        if (orderItem == null) {
            return "redirect:/order-items";
        }
        if (orderItem.getOrder() == null) {
            orderItem.setOrder(new Order());
        }
        if (orderItem.getProduct() == null) {
            orderItem.setProduct(new Product());
        }

        model.addAttribute("orderItem", orderItem);
        populateReferenceData(model);
        return "order-items/form";
    }

    @PostMapping("/{id}")
    public String updateOrderItem(@PathVariable Long id,
                                  @Valid @ModelAttribute("orderItem") OrderItem orderItem,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        validateRelations(orderItem, bindingResult);
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "order-items/form";
        }

        restTemplate.put(API_BASE_URL + "/order-items/" + id, orderItem);
        redirectAttributes.addFlashAttribute("success", "Позиция заказа обновлена");
        return "redirect:/order-items";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrderItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        restTemplate.delete(API_BASE_URL + "/order-items/" + id);
        redirectAttributes.addFlashAttribute("success", "Позиция заказа удалена");
        return "redirect:/order-items";
    }

    private List<OrderItem> fetchOrderItems() {
        ResponseEntity<List<OrderItem>> response = restTemplate.exchange(
                API_BASE_URL + "/order-items",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<OrderItem>>() {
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

    private void populateReferenceData(Model model) {
        model.addAttribute("orders", fetchOrders());
        model.addAttribute("products", fetchProducts());
    }

    private void validateRelations(OrderItem orderItem, BindingResult bindingResult) {
        if (orderItem.getOrder() == null || orderItem.getOrder().getId() == null) {
            bindingResult.rejectValue("order", "order.required", "Выберите заказ");
        }
        if (orderItem.getProduct() == null || orderItem.getProduct().getId() == null) {
            bindingResult.rejectValue("product", "product.required", "Выберите продукт");
        }
    }
}

