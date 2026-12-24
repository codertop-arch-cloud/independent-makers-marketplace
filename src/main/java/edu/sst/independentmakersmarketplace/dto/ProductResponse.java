package edu.sst.independentmakersmarketplace.dto;

import java.util.LinkedHashSet;
import java.util.Set;

public class ProductResponse {

    private Long id;
    private String productName;
    private String description;
    private Set<String> categoryTags;
    private Long sellerId;
    private String sellerShopName;

    public ProductResponse() {
    }

    public ProductResponse(Long id, String productName, String description,
            Set<String> categoryTags, Long sellerId, String sellerShopName) {
        this.id = id;
        this.productName = productName;
        this.description = description;
        this.categoryTags = categoryTags == null ? new LinkedHashSet<>() : new LinkedHashSet<>(categoryTags);
        this.sellerId = sellerId;
        this.sellerShopName = sellerShopName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(Set<String> categoryTags) {
        this.categoryTags = categoryTags == null ? new LinkedHashSet<>() : new LinkedHashSet<>(categoryTags);
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerShopName() {
        return sellerShopName;
    }

    public void setSellerShopName(String sellerShopName) {
        this.sellerShopName = sellerShopName;
    }
}
