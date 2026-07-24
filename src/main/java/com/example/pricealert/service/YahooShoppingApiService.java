package com.example.pricealert.service;

import com.example.pricealert.dto.YahooItem;
import com.example.pricealert.dto.YahooSearchResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Service
public class YahooShoppingApiService {

    private final RestClient restClient;
    private final String appId;

    public YahooShoppingApiService(
            @Value("${yahoo.api.base-url}") String baseUrl,
            @Value("${yahoo.api.app-id}") String appId) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.appId = appId;
    }

    /** キーワード検索で最も一致する商品を1件取得(商品登録時に使用) */
    public Optional<YahooItem> searchByKeyword(String keyword) {
        YahooSearchResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("appid", appId)
                        .queryParam("query", keyword)
                        .queryParam("results", 1)
                        .build())
                .retrieve()
                .body(YahooSearchResponse.class);

        return firstHit(response);
    }

    /**
     * 同じキーワードで再検索し、登録時と同じ商品コードのものを探す(定期巡回で使用)。
     * Yahoo!ショッピングAPIには商品コード直接検索がないための代替手段。
     */
    public Optional<YahooItem> findByKeywordAndCode(String keyword, String code) {
        YahooSearchResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("appid", appId)
                        .queryParam("query", keyword)
                        .queryParam("results", 30)
                        .build())
                .retrieve()
                .body(YahooSearchResponse.class);

        if (response == null || response.getHits() == null) return Optional.empty();
        return response.getHits().stream()
                .filter(item -> code.equals(item.getCode()))
                .findFirst();
    }

    private Optional<YahooItem> firstHit(YahooSearchResponse response) {
        if (response == null || response.getHits() == null) return Optional.empty();
        List<YahooItem> hits = response.getHits();
        if (hits.isEmpty()) return Optional.empty();
        return Optional.ofNullable(hits.get(0));
    }
}
