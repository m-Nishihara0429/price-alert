package com.example.pricealert.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String itemCode;

    /** 再チェック時に同じ商品を検索し直すためのキーワード(Yahoo!ショッピングAPIはコード直接検索ができないため) */
    @Column(nullable = false)
    private String searchKeyword;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1000)
    private String itemUrl;

    @Column(length = 1000)
    private String imageUrl;

    private Integer targetPrice;

    private Integer lastKnownPrice;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
