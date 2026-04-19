package com.watchstore.controller;

import com.watchstore.model.OrderItem;
import com.watchstore.model.OrderForm;
import com.watchstore.model.Watch;
import com.watchstore.model.User;
import com.watchstore.model.Order;
import com.watchstore.model.CartItem;
import com.watchstore.repository.UserRepository;
import com.watchstore.service.CartService;
import com.watchstore.service.OrderService;
import com.watchstore.service.WatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import javax.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.List;

@Controller
public class OrderController {
    @Autowired
    private WatchService watchService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/checkout/{watchId}")
    public String checkout(@PathVariable Long watchId, Model model, HttpSession session, Authentication authentication) {
        Watch watch = watchService.getWatchById(watchId);
        if (watch == null) {
            return "redirect:/";
        }

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login?redirect=/checkout/" + watchId;
        }

        OrderForm form = new OrderForm();
        form.setWatchId(watchId);

        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        if (user != null) {
            form.setFullName(user.getFullName().trim().isEmpty() ? user.getUsername() : user.getFullName());
            form.setPhone(user.getPhone());
            form.setAddress(user.getAddress());
            form.setCity(user.getCity());
            form.setState(user.getState());
            form.setPincode(user.getZipCode());
        }

        List<String> colors = Arrays.asList("Black", "Silver", "Navy Blue", "Rose Gold");
        List<String> sizes = Arrays.asList("38mm", "40mm", "42mm", "44mm");
        List<String> paymentMethods = Arrays.asList("Cash on Delivery", "UPI", "Credit/Debit Card");

        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        model.addAttribute("watch", watch);
        model.addAttribute("orderForm", form);
        model.addAttribute("colors", colors);
        model.addAttribute("sizes", sizes);
        model.addAttribute("paymentMethods", paymentMethods);
        model.addAttribute("isCartCheckout", false);
        return "checkout";
    }

    @PostMapping("/checkout/place")
    public String placeOrder(@ModelAttribute OrderForm orderForm, Model model, HttpSession session, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username);
            if (user == null) {
                user = userRepository.findByEmail(username);
            }
            String actualUsername = user != null ? user.getUsername() : username;

            if (orderForm.getFullName() == null || orderForm.getFullName().isEmpty()
                    || orderForm.getAddress() == null || orderForm.getAddress().isEmpty()
                    || orderForm.getCity() == null || orderForm.getCity().isEmpty()
                    || orderForm.getState() == null || orderForm.getState().isEmpty()
                    || orderForm.getPincode() == null || orderForm.getPincode().isEmpty()
                    || orderForm.getPhone() == null || orderForm.getPhone().isEmpty()
                    || orderForm.getPaymentMethod() == null || orderForm.getPaymentMethod().isEmpty()) {
                model.addAttribute("errorMessage", "Please fill in all required fields before placing your order.");
                return "order-confirmation";
            }

            Order order = new Order();
            order.setUsername(actualUsername);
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
                    model.addAttribute("errorMessage", "Watch not found. Please try again.");
                    return "order-confirmation";
                }

                OrderItem item = new OrderItem(watch, orderForm.getQuantity() > 0 ? orderForm.getQuantity() : 1, orderForm.getSelectedColor(), orderForm.getSelectedSize());
                item.setOrder(order);
                order.getOrderItems().add(item);
                totalPrice = item.getTotalPrice();
            } else {
                // Cart checkout
                String sessionId = session.getId();
                List<CartItem> cartItems = cartService.getCartItems(sessionId);
                if (cartItems.isEmpty()) {
                    model.addAttribute("errorMessage", "Your cart is empty. Please add items before placing an order.");
                    return "order-confirmation";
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
            orderService.saveOrder(order);

            String sessionId = session.getId();
            model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
            model.addAttribute("order", order);
            model.addAttribute("orderSuccess", true);
            return "order-confirmation";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Oops! Something went wrong while processing your order. Please try again.");
            model.addAttribute("orderSuccess", false);
            return "order-confirmation";
        }
    }

    @PostMapping("/orders/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        Order order = orderService.getOrderById(orderId);

        if (order == null || !order.getUsername().equals(username)) {
            return "redirect:/orders";
        }

        if (!"Cancelled".equals(order.getStatus())) {
            order.setStatus("Cancelled");
            orderService.saveOrder(order);
        }

        return "redirect:/orders";
    }

    @GetMapping("/orders/{orderId}")
    public String orderDetails(@PathVariable Long orderId, Model model, HttpSession session, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        String actualUsername = user != null ? user.getUsername() : username;

        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUsername().equals(actualUsername)) {
            return "redirect:/orders";
        }

        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        model.addAttribute("order", order);
        return "order-detail";
    }
}
