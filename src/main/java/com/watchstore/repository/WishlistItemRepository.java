package com.watchstore.repository;

import com.watchstore.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUsername(String username);
    WishlistItem findByUsernameAndWatchId(String username, Long watchId);
    @Modifying
    void deleteByUsername(String username);
}