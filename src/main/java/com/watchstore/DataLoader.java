package com.watchstore;

import com.watchstore.model.User;
import com.watchstore.model.Watch;
import com.watchstore.service.UserService;
import com.watchstore.service.WatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    @Autowired
    private WatchService watchService;

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Create default user
        User user = new User("admin", "password", "admin@watchstore.com", "Admin", "User");
        user.setPhone("123-456-7890");
        user.setAddress("123 Main St");
        user.setCity("New York");
        user.setState("NY");
        user.setZipCode("10001");
        user.setRole("ADMIN");
        userService.saveUser(user);

        // Create watches with categories
        watchService.saveWatch(new Watch("Rolex Submariner", "Rolex", "Luxury", 10000.0, "Professional diving watch with exceptional water resistance", "https://images.unsplash.com/photo-1524592094714-0f0654e20314?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Omega Speedmaster", "Omega", "Luxury", 5000.0, "The legendary Moon watch worn by astronauts", "https://images.unsplash.com/photo-1547996160-81dfa63595aa?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Tag Heuer Carrera", "Tag Heuer", "Sport", 3500.0, "Iconic chronograph for racing enthusiasts", "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Seiko Presage", "Seiko", "Classic", 500.0, "Elegant automatic watch with Japanese precision", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Casio G-Shock", "Casio", "Sport", 150.0, "Tough digital watch built for extreme conditions", "https://images.unsplash.com/photo-1547996160-81dfa63595aa?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Tissot Le Locle", "Tissot", "Classic", 800.0, "Timeless Swiss craftsmanship and elegance", "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Cartier Tank", "Cartier", "Designer", 4500.0, "Iconic rectangular design with Art Deco inspiration", "https://images.unsplash.com/photo-1524592094714-0f0654e20314?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Patek Philippe Nautilus", "Patek Philippe", "Luxury", 25000.0, "Ultra-rare luxury sports watch", "https://images.unsplash.com/photo-1547996160-81dfa63595aa?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
        watchService.saveWatch(new Watch("Audemars Piguet Royal Oak", "Audemars Piguet", "Designer", 15000.0, "Revolutionary octagonal design with integrated bracelet", "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80"));
    }
}