package com.example.pricealert.service;

import com.example.pricealert.dto.YahooItem;
import com.example.pricealert.entity.PriceHistory;
import com.example.pricealert.entity.Product;
import com.example.pricealert.repository.PriceHistoryRepository;
import com.example.pricealert.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final YahooShoppingApiService yahooShoppingApiService;
    private final NotificationService notificationService;

    public ProductService(ProductRepository productRepository,
                           PriceHistoryRepository priceHistoryRepository,
                           YahooShoppingApiService yahooShoppingApiService,
                           NotificationService notificationService) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.yahooShoppingApiService = yahooShoppingApiService;
        this.notificationService = notificationService;
    }

    /** キーワードから商品を検索し、監視対象として登録する */
    @Transactional
    public Product registerByKeyword(String keyword, Integer targetPrice) {
        YahooItem item = yahooShoppingApiService.searchByKeyword(keyword)
                .orElseThrow(() -> new NoSuchElementException("商品が見つかりませんでした: " + keyword));

        Product product = new Product();
        product.setItemCode(item.getCode());
        product.setSearchKeyword(keyword);
        product.setName(item.getName());
        product.setItemUrl(item.getUrl());
        product.setImageUrl(item.getMediumImageUrl());
        product.setTargetPrice(targetPrice);
        product.setLastKnownPrice(item.getPrice());

        Product saved = productRepository.save(product);
        priceHistoryRepository.save(new PriceHistory(saved, item.getPrice()));
        return saved;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public List<PriceHistory> getPriceHistory(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("商品が見つかりません: id=" + productId));
        return priceHistoryRepository.findByProductOrderByCheckedAtDesc(product);
    }

    public void delete(Long productId) {
        productRepository.deleteById(productId);
    }

    /** 1商品の価格を再取得し、下がっていれば履歴保存 + 通知(スケジューラから呼ばれる) */
    @Transactional
    public void checkPrice(Product product, String notifyEmail) {
        yahooShoppingApiService.findByKeywordAndCode(product.getSearchKeyword(), product.getItemCode()).ifPresent(item -> {
            int newPrice = item.getPrice();
            int oldPrice = product.getLastKnownPrice() != null ? product.getLastKnownPrice() : newPrice;

            if (newPrice != oldPrice) {
                priceHistoryRepository.save(new PriceHistory(product, newPrice));
                product.setLastKnownPrice(newPrice);
                productRepository.save(product);
            }

            boolean droppedBelowTarget = product.getTargetPrice() != null && newPrice <= product.getTargetPrice();
            if (newPrice < oldPrice || droppedBelowTarget) {
                if (notifyEmail != null && !notifyEmail.isBlank()) {
                    notificationService.sendPriceDropAlert(notifyEmail, product, oldPrice, newPrice);
                }
            }
        });
    }
}
