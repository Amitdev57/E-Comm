package com.watchstore.repository;

import com.watchstore.model.Watch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WatchRepository extends JpaRepository<Watch, Long> {
    List<Watch> findByCategory(String category);
    List<Watch> findByBrand(String brand);
}