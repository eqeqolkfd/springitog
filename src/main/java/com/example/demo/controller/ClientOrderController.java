package com.example.demo.controller;

import com.example.demo.dto.ClientOrderForm;
import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class ClientOrderController {
    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private static final String API_BASE_URL = "http://localhost:8080/api";

    @GetMapping("/my/orders")
    public String showMyOrders(Model model, Authentication authentication) {
        User currentUser = findCurrentUser(authentication);
        ClientOrderForm form = new ClientOrderForm();
        form.setEmail(currentUser.getEmail());

        Customer customer = fetchCustomerByEmail(currentUser.getEmail());
        if (customer != null) {
            form.setFirstName(customer.getFirstName());
            form.setLastName(customer.getLastName());
            form.setPhone(customer.getPhone());
        }

        model.addAttribute("orderForm", form);
        model.addAttribute("products", fetchProducts());
        model.addAttribute("orders", customer != null ? fetchOrdersByCustomer(customer.getId()) : List.of());
        model.addAttribute("customerProfile", customer);
        return "client/my-orders";
    }

    @PostMapping("/my/orders")
    public String createOrder(@Valid @ModelAttribute("orderForm") ClientOrderForm orderForm,
                              BindingResult bindingResult,
                              Model model,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        User currentUser = findCurrentUser(authentication);

        if (orderForm.getEmail() == null || orderForm.getEmail().isBlank()) {
            orderForm.setEmail(currentUser.getEmail());
        }

        Product product = fetchProduct(orderForm.getProductId());
        if (product == null) {
            bindingResult.rejectValue("productId", "product.notFound", "Продукт не найден");
        }

        if (bindingResult.hasErrors()) {
            Customer customer = fetchCustomerByEmail(orderForm.getEmail());
            model.addAttribute("products", fetchProducts());
            model.addAttribute("orders", customer != null ? fetchOrdersByCustomer(customer.getId()) : List.of());
            model.addAttribute("customerProfile", customer);
            return "client/my-orders";
        }

        Customer customer = upsertCustomerProfile(orderForm);
        double subtotal = product.getPrice() * orderForm.getQuantity();

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("НОВЫЙ");
        order.setTotalAmount(subtotal);

        Order createdOrder = restTemplate.postForObject(API_BASE_URL + "/orders", order, Order.class);

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(createdOrder);
        orderItem.setProduct(product);
        orderItem.setQuantity(orderForm.getQuantity());
        orderItem.setSubtotal(subtotal);
        restTemplate.postForObject(API_BASE_URL + "/order-items", orderItem, OrderItem.class);

        redirectAttributes.addFlashAttribute("success", "Заказ успешно отправлен. Мы скоро свяжемся с вами!");
        return "redirect:/my/orders";
    }

    private User findCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));
    }

    private List<Product> fetchProducts() {
        ResponseEntity<List<Product>> response = restTemplate.exchange(
                API_BASE_URL + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Product>>() {}
        );
        return response.getBody();
    }

    private Product fetchProduct(Long id) {
        if (id == null) {
            return null;
        }
        try {
            return restTemplate.getForObject(API_BASE_URL + "/products/" + id, Product.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    private List<Order> fetchOrdersByCustomer(Long customerId) {
        ResponseEntity<List<Order>> response = restTemplate.exchange(
                API_BASE_URL + "/orders/customer/" + customerId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Order>>() {}
        );
        return response.getBody();
    }

    private Customer fetchCustomerByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(API_BASE_URL + "/customers/search")
                    .queryParam("email", email)
                    .toUriString();
            return restTemplate.getForObject(url, Customer.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    private Customer upsertCustomerProfile(ClientOrderForm form) {
        Customer existing = fetchCustomerByEmail(form.getEmail());
        Customer payload = new Customer();
        payload.setFirstName(form.getFirstName());
        payload.setLastName(form.getLastName());
        payload.setEmail(form.getEmail());
        payload.setPhone(form.getPhone());

        if (existing == null) {
            return restTemplate.postForObject(API_BASE_URL + "/customers", payload, Customer.class);
        }

        payload.setId(existing.getId());
        restTemplate.exchange(
                API_BASE_URL + "/customers/" + existing.getId(),
                HttpMethod.PUT,
                new HttpEntity<>(payload),
                Customer.class
        );
        return payload;
    }
}

