package com.watchstore.controller;

import com.watchstore.model.WishlistItem;
import com.watchstore.model.Watch;
import com.watchstore.model.CartItem;
import com.watchstore.model.User;
import com.watchstore.model.Order;
import com.watchstore.model.OrderForm;
import com.watchstore.service.WishlistService;
import com.watchstore.service.WatchService;
import com.watchstore.service.CartService;
import com.watchstore.service.OrderService;
import com.watchstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Arrays;

@Controller
public class WatchController {
    @Autowired
    private WatchService watchService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WishlistService wishlistService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("watches", watchService.getAllWatches());
        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        return "home";
    }

    @GetMapping("/watch/{id}")
    public String product(@PathVariable Long id, Model model, HttpSession session) {
        Watch watch = watchService.getWatchById(id);
        if (watch == null) {
            return "redirect:/";
        }
        model.addAttribute("watch", watch);
        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        return "product";
    }

    @PostMapping("/cart/add/{watchId}")
    public String addToCart(@PathVariable Long watchId, HttpSession session) {
        String sessionId = session.getId();
        cartService.addToCart(sessionId, watchId);
        return "redirect:/";
    }

    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        String sessionId = session.getId();
        List<CartItem> cartItems = cartService.getCartItems(sessionId);
        double cartTotal = cartService.getCartTotal(sessionId);
        int cartItemCount = cartService.getCartItemCount(sessionId);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", cartItemCount);
        return "cart";
    }

    @PostMapping("/cart/remove/{cartItemId}")
    public String removeFromCart(@PathVariable Long cartItemId, HttpSession session) {
        String sessionId = session.getId();
        cartService.removeFromCart(sessionId, cartItemId);
        return "redirect:/cart";
    }

    @PostMapping("/cart/update/{cartItemId}")
    public String updateCartItem(@PathVariable Long cartItemId,
                                @RequestParam int quantity,
                                HttpSession session) {
        String sessionId = session.getId();
        cartService.updateQuantity(sessionId, cartItemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session) {
        String sessionId = session.getId();
        cartService.clearCart(sessionId);
        return "redirect:/cart";
    }

    @GetMapping("/category/{category}")
    public String getWatchesByCategory(@PathVariable String category, Model model, HttpSession session) {
        List<Watch> watches = watchService.getWatchesByCategory(category);
        String sessionId = session.getId();
        int cartItemCount = cartService.getCartItemCount(sessionId);

        model.addAttribute("watches", watches);
        model.addAttribute("category", category);
        model.addAttribute("cartItemCount", cartItemCount);
        return "category";
    }

    @GetMapping("/brand/{brand}")
    public String getWatchesByBrand(@PathVariable String brand, Model model, HttpSession session) {
        List<Watch> watches = watchService.getWatchesByBrand(brand);
        String sessionId = session.getId();
        int cartItemCount = cartService.getCartItemCount(sessionId);

        model.addAttribute("watches", watches);
        model.addAttribute("brand", brand);
        model.addAttribute("cartItemCount", cartItemCount);
        return "category";
    }

    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }
        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        return "profile";
    }

    @GetMapping("/settings")
    public String settings(Model model, HttpSession session) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login?redirect=/settings";
        }
        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        return "settings";
    }

    @GetMapping("/orders")
    public String orders(Model model, HttpSession session) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String authName = auth.getName();
        User user = userRepository.findByUsername(authName);
        if (user == null) {
            user = userRepository.findByEmail(authName);
        }
        String username = user != null ? user.getUsername() : authName;
        List<Order> orders = orderService.getOrdersByUsername(username);

        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/wishlist/add/{watchId}")
    public String addToWishlist(@PathVariable Long watchId, HttpSession session, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        String actualUsername = user != null ? user.getUsername() : username;

        wishlistService.addToWishlist(actualUsername, watchId);
        return "redirect:/watch/" + watchId;
    }

    @GetMapping("/wishlist")
    public String wishlist(Model model, HttpSession session, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        String actualUsername = user != null ? user.getUsername() : username;

        List<WishlistItem> wishlistItems = wishlistService.getWishlistItems(actualUsername);
        int wishlistItemCount = wishlistService.getWishlistItemCount(actualUsername);

        String sessionId = session.getId();
        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        model.addAttribute("wishlistItems", wishlistItems);
        model.addAttribute("wishlistItemCount", wishlistItemCount);
        return "wishlist";
    }

    @PostMapping("/wishlist/remove/{wishlistItemId}")
    public String removeFromWishlist(@PathVariable Long wishlistItemId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        String actualUsername = user != null ? user.getUsername() : username;

        wishlistService.removeFromWishlist(actualUsername, wishlistItemId);
        return "redirect:/wishlist";
    }

    @PostMapping("/wishlist/clear")
    public String clearWishlist(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByEmail(username);
        }
        String actualUsername = user != null ? user.getUsername() : username;

        wishlistService.clearWishlist(actualUsername);
        return "redirect:/wishlist";
    }

    @GetMapping("/checkout/cart")
    public String checkoutCart(Model model, HttpSession session, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login?redirect=/checkout/cart";
        }

        String sessionId = session.getId();
        List<CartItem> cartItems = cartService.getCartItems(sessionId);
        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        double cartTotal = cartService.getCartTotal(sessionId);

        OrderForm form = new OrderForm();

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

        List<String> paymentMethods = Arrays.asList("Cash on Delivery", "UPI", "Credit/Debit Card");

        model.addAttribute("cartItemCount", cartService.getCartItemCount(sessionId));
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("orderForm", form);
        model.addAttribute("paymentMethods", paymentMethods);
        model.addAttribute("isCartCheckout", true);
        return "checkout";
    }
}
