package com.example.pricealert.dto;

import jakarta.validation.constraints.NotBlank;

public class ProductRegisterRequest {

    @NotBlank(message = "検索キーワードを入力してください")
    private String keyword;

    private Integer targetPrice;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Integer getTargetPrice() { return targetPrice; }
    public void setTargetPrice(Integer targetPrice) { this.targetPrice = targetPrice; }
}
