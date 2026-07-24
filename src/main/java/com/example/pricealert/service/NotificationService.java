package com.example.pricealert.service;

import com.example.pricealert.entity.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPriceDropAlert(String toAddress, Product product, int oldPrice, int newPrice) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(toAddress);
        message.setSubject("【価格ダウン】" + product.getName());
        message.setText("""
                監視中の商品が値下がりしました。

                商品名: %s
                以前の価格: %d円
                現在の価格: %d円
                商品URL: %s
                """.formatted(product.getName(), oldPrice, newPrice, product.getItemUrl()));
        mailSender.send(message);
    }
}
