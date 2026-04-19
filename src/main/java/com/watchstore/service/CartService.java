package com.watchstore.service;

import com.watchstore.model.CartItem;
import com.watchstore.model.Watch;
import com.watchstore.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {
    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private WatchService watchService;

    public List<CartItem> getCartItems(String sessionId) {
        return cartItemRepository.findBySessionId(sessionId);
    }

    public void addToCart(String sessionId, Long watchId) {
        Watch watch = watchService.getWatchById(watchId);
        if (watch == null) {
            return;
        }

        CartItem existingItem = cartItemRepository.findBySessionIdAndWatchId(sessionId, watchId);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + 1);
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem(watch, 1, sessionId);
            cartItemRepository.save(newItem);
        }
    }

    @Transactional
    public void removeFromCart(String sessionId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId).orElse(null);
        if (item != null && item.getSessionId().equals(sessionId)) {
            cartItemRepository.delete(item);
        }
    }

    @Transactional
    public void updateQuantity(String sessionId, Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId).orElse(null);
        if (item != null && item.getSessionId().equals(sessionId)) {
            if (quantity <= 0) {
                cartItemRepository.delete(item);
            } else {
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            }
        }
    }

    @Transactional
    public void clearCart(String sessionId) {
        cartItemRepository.deleteBySessionId(sessionId);
    }

    public double getCartTotal(String sessionId) {
        List<CartItem> items = getCartItems(sessionId);
        return items.stream().mapToDouble(CartItem::getTotalPrice).sum();
    }

    public int getCartItemCount(String sessionId) {
        List<CartItem> items = getCartItems(sessionId);
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }
}