package com.example.pricealert.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class YahooItem {
    private String name;
    private String code;
    private String url;
    private Integer price;
    private Image image;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Image getImage() { return image; }
    public void setImage(Image image) { this.image = image; }

    public String getMediumImageUrl() {
        return image != null ? image.getMedium() : null;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Image {
        private String small;
        private String medium;
        public String getSmall() { return small; }
        public void setSmall(String small) { this.small = small; }
        public String getMedium() { return medium; }
        public void setMedium(String medium) { this.medium = medium; }
    }
}
