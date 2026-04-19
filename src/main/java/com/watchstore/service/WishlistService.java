package com.watchstore.service;

import com.watchstore.model.Watch;
import com.watchstore.model.WishlistItem;
import com.watchstore.repository.WishlistItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {
    @Autowired
    private WishlistItemRepository wishlistItemRepository;

    @Autowired
    private WatchService watchService;

    public List<WishlistItem> getWishlistItems(String username) {
        return wishlistItemRepository.findByUsername(username);
    }

    public void addToWishlist(String username, Long watchId) {
        Watch watch = watchService.getWatchById(watchId);
        if (watch == null) {
            return;
        }

        WishlistItem existingItem = wishlistItemRepository.findByUsernameAndWatchId(username, watchId);
        if (existingItem == null) {
            WishlistItem newItem = new WishlistItem(watch, username);
            wishlistItemRepository.save(newItem);
        }
    }

    @Transactional
    public void removeFromWishlist(String username, Long wishlistItemId) {
        WishlistItem item = wishlistItemRepository.findById(wishlistItemId).orElse(null);
        if (item != null && item.getUsername().equals(username)) {
            wishlistItemRepository.delete(item);
        }
    }

    @Transactional
    public void clearWishlist(String username) {
        wishlistItemRepository.deleteByUsername(username);
    }

    public int getWishlistItemCount(String username) {
        return getWishlistItems(username).size();
    }
}