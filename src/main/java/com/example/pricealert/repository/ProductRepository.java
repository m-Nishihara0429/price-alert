package com.example.pricealert.repository;

import com.example.pricealert.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByItemCode(String itemCode);
}
