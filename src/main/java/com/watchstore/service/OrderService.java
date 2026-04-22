package com.watchstore.service;

import com.watchstore.model.*;
import com.watchstore.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private com.watchstore.service.WatchService watchService;

    @Autowired
    private com.watchstore.service.CartService cartService;

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByUsername(String username) {
        return orderRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }

    public Order createOrderFromForm(OrderForm orderForm, String username, String sessionId) throws Exception {
        Order order = new Order();
        order.setUsername(username);
        order.setFullName(orderForm.getFullName());
        order.setAddress(orderForm.getAddress());
        order.setCity(orderForm.getCity());
        order.setState(orderForm.getState());
        order.setPincode(orderForm.getPincode());
        order.setPhone(orderForm.getPhone());
        order.setPaymentMethod(orderForm.getPaymentMethod());
        order.setStatus("Confirmed");

        double totalPrice = 0;

        if (orderForm.getWatchId() != null) {
            // Single item checkout
            Watch watch = watchService.getWatchById(orderForm.getWatchId());
            if (watch == null) {
                throw new Exception("Watch not found");
            }

            OrderItem item = new OrderItem(watch, orderForm.getQuantity() > 0 ? orderForm.getQuantity() : 1,
                                         orderForm.getSelectedColor(), orderForm.getSelectedSize());
            item.setOrder(order);
            order.getOrderItems().add(item);
            totalPrice = item.getTotalPrice();
        } else {
            // Cart checkout
            List<CartItem> cartItems = cartService.getCartItems(sessionId);
            if (cartItems.isEmpty()) {
                throw new Exception("Cart is empty");
            }

            for (CartItem cartItem : cartItems) {
                OrderItem item = new OrderItem(cartItem.getWatch(), cartItem.getQuantity(), "Default", "Default");
                item.setOrder(order);
                order.getOrderItems().add(item);
                totalPrice += item.getTotalPrice();
            }

            // Clear cart after order
            cartService.clearCart(sessionId);
        }

        order.setTotalPrice(totalPrice);
        return saveOrder(order);
    }
}
