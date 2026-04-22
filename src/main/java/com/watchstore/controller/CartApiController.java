package com.watchstore.controller;

import com.watchstore.model.CartItem;
import com.watchstore.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:5173")
public class CartApiController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart(HttpSession session) {
        String sessionId = session.getId();
        List<CartItem> items = cartService.getCartItems(sessionId);
        double total = cartService.getCartTotal(sessionId);
        int itemCount = cartService.getCartItemCount(sessionId);

        Map<String, Object> response = new HashMap<>();
        response.put("items", items);
        response.put("total", total);
        response.put("itemCount", itemCount);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/add/{watchId}")
    public ResponseEntity<Map<String, Object>> addToCart(@PathVariable Long watchId, HttpSession session) {
        String sessionId = session.getId();
        cartService.addToCart(sessionId, watchId);

        return getCart(session);
    }

    @PostMapping("/update/{cartItemId}")
    public ResponseEntity<Map<String, Object>> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestBody Map<String, Integer> request,
            HttpSession session) {
        String sessionId = session.getId();
        int quantity = request.get("quantity");
        cartService.updateQuantity(sessionId, cartItemId, quantity);

        return getCart(session);
    }

    @PostMapping("/remove/{cartItemId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long cartItemId, HttpSession session) {
        String sessionId = session.getId();
        cartService.removeFromCart(sessionId, cartItemId);

        return getCart(session);
    }

    @PostMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearCart(HttpSession session) {
        String sessionId = session.getId();
        cartService.clearCart(sessionId);

        return getCart(session);
    }
}