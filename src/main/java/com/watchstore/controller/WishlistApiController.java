package com.watchstore.controller;

import com.watchstore.model.User;
import com.watchstore.model.WishlistItem;
import com.watchstore.repository.UserRepository;
import com.watchstore.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "http://localhost:5173")
public class WishlistApiController {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private UserRepository userRepository;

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
    public ResponseEntity<Map<String, Object>> getWishlist(Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        List<WishlistItem> items = wishlistService.getWishlistItems(username);
        int itemCount = wishlistService.getWishlistItemCount(username);

        Map<String, Object> response = new HashMap<>();
        response.put("items", items);
        response.put("itemCount", itemCount);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/add/{watchId}")
    public ResponseEntity<Map<String, Object>> addToWishlist(@PathVariable Long watchId, Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        wishlistService.addToWishlist(username, watchId);

        return getWishlist(authentication);
    }

    @PostMapping("/remove/{wishlistItemId}")
    public ResponseEntity<Map<String, Object>> removeFromWishlist(@PathVariable Long wishlistItemId, Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        wishlistService.removeFromWishlist(username, wishlistItemId);

        return getWishlist(authentication);
    }

    @PostMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearWishlist(Authentication authentication) {
        String username = getUsername(authentication);
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        wishlistService.clearWishlist(username);

        return getWishlist(authentication);
    }
}