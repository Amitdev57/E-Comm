package com.watchstore.repository;

import com.watchstore.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findBySessionId(String sessionId);
    CartItem findBySessionIdAndWatchId(String sessionId, Long watchId);
    @Modifying
    void deleteBySessionId(String sessionId);
}