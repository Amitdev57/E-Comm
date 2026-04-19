package com.watchstore.service;

import com.watchstore.model.Watch;
import com.watchstore.repository.WatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WatchService {
    @Autowired
    private WatchRepository watchRepository;

    public List<Watch> getAllWatches() {
        return watchRepository.findAll();
    }

    public Watch saveWatch(Watch watch) {
        return watchRepository.save(watch);
    }

    public Watch getWatchById(Long id) {
        return watchRepository.findById(id).orElse(null);
    }

    public List<Watch> getWatchesByCategory(String category) {
        return watchRepository.findByCategory(category);
    }

    public List<Watch> getWatchesByBrand(String brand) {
        return watchRepository.findByBrand(brand);
    }
}