package com.example.pricealert.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class YahooSearchResponse {
    private List<YahooItem> hits;
    private Integer totalResultsAvailable;

    public List<YahooItem> getHits() { return hits; }
    public void setHits(List<YahooItem> hits) { this.hits = hits; }
    public Integer getTotalResultsAvailable() { return totalResultsAvailable; }
    public void setTotalResultsAvailable(Integer totalResultsAvailable) { this.totalResultsAvailable = totalResultsAvailable; }
}
