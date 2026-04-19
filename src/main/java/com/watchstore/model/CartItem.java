package com.watchstore.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.JoinColumn;

@Entity
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "watch_id")
    private Watch watch;

    private int quantity;
    private String sessionId; // For session-based cart (since no user authentication)

    public CartItem() {}

    public CartItem(Watch watch, int quantity, String sessionId) {
        this.watch = watch;
        this.quantity = quantity;
        this.sessionId = sessionId;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Watch getWatch() { return watch; }
    public void setWatch(Watch watch) { this.watch = watch; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public double getTotalPrice() {
        return watch.getPrice() * quantity;
    }
}