package com.example.pricealert.controller;

import com.example.pricealert.dto.ProductRegisterRequest;
import com.example.pricealert.entity.PriceHistory;
import com.example.pricealert.entity.Product;
import com.example.pricealert.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> list() {
        return productService.findAll();
    }

    @PostMapping
    public ResponseEntity<Product> register(@Valid @RequestBody ProductRegisterRequest request) {
        Product product = productService.registerByKeyword(request.getKeyword(), request.getTargetPrice());
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @GetMapping("/{id}/history")
    public List<PriceHistory> history(@PathVariable Long id) {
        return productService.getPriceHistory(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
