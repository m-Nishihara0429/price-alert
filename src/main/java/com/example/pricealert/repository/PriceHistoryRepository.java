package com.example.pricealert.repository;

import com.example.pricealert.entity.PriceHistory;
import com.example.pricealert.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    List<PriceHistory> findByProductOrderByCheckedAtDesc(Product product);
    PriceHistory findFirstByProductOrderByCheckedAtDesc(Product product);
}
