package com.example.pricealert.scheduler;

import com.example.pricealert.entity.Product;
import com.example.pricealert.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PriceCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(PriceCheckScheduler.class);

    private final ProductService productService;
    private final long requestIntervalMs;
    private final String notifyEmail;

    public PriceCheckScheduler(ProductService productService,
                                @Value("${price.check.request-interval-ms}") long requestIntervalMs,
                                @Value("${alert.notify-email}") String notifyEmail) {
        this.productService = productService;
        this.requestIntervalMs = requestIntervalMs;
        this.notifyEmail = notifyEmail;
    }

    @Scheduled(fixedRateString = "${price.check.interval-ms}")
    public void checkAllProducts() {
        List<Product> products = productService.findAll();
        log.info("価格巡回バッチ開始: {}件の商品をチェックします", products.size());

        for (Product product : products) {
            try {
                productService.checkPrice(product, notifyEmail);
            } catch (Exception e) {
                log.warn("価格チェックに失敗しました: itemCode={}, error={}", product.getItemCode(), e.getMessage());
            }

            try {
                Thread.sleep(requestIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("価格巡回バッチ終了");
    }
}
