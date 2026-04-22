package com.watchstore.controller;

import com.watchstore.model.Watch;
import com.watchstore.service.WatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class WatchApiController {

    @Autowired
    private WatchService watchService;

    @GetMapping("/watches")
    public ResponseEntity<List<Watch>> getAllWatches() {
        List<Watch> watches = watchService.getAllWatches();
        return ResponseEntity.ok(watches);
    }

    @GetMapping("/watch/{id}")
    public ResponseEntity<Watch> getWatchById(@PathVariable Long id) {
        Watch watch = watchService.getWatchById(id);
        if (watch == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(watch);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Watch>> getWatchesByCategory(@PathVariable String category) {
        List<Watch> watches = watchService.getWatchesByCategory(category);
        return ResponseEntity.ok(watches);
    }

    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<Watch>> getWatchesByBrand(@PathVariable String brand) {
        List<Watch> watches = watchService.getWatchesByBrand(brand);
        return ResponseEntity.ok(watches);
    }
}