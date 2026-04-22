package com.watchstore.controller;

import com.watchstore.model.Order;
import com.watchstore.model.OrderForm;
import com.watchstore.model.User;
import com.watchstore.repository.UserRepository;
import com.watchstore.service.CartService;
import com.watchstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderApiController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;

    private String getUsername(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        return user != null ? user.getUsername() : username;
    }

    @GetMapping
    public ResponseEntity<List<Order>> getOrders(Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        List<Order> orders = orderService.getOrdersByUsername(username);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId, Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(order);
    }

    @PostMapping("/place")
    public ResponseEntity<Map<String, Object>> placeOrder(
            @RequestBody OrderForm orderForm,
            Authentication authentication,
            HttpSession session) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            Order order = orderService.createOrderFromForm(orderForm, username, session.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("order", order);
            response.put("success", true);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to place order: " + e.getMessage());
            response.put("success", false);

            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/cancel/{orderId}")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable Long orderId, Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        if (!"Confirmed".equals(order.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Order cannot be cancelled"));
        }

        order.setStatus("Cancelled");
        orderService.saveOrder(order);

        return ResponseEntity.ok(Map.of("message", "Order cancelled successfully"));
    }
}