package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Set;

public class ProductReplaceRequest {

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotBlank(message = "Product description is required")
    private String description;

    private Set<@NotBlank(message = "Category tag cannot be blank") String> categoryTags = new HashSet<>();

    @NotNull(message = "Seller ID is required")
    private Long sellerId;

    public ProductReplaceRequest() {
    }

    public ProductReplaceRequest(String productName, String description,
            Set<String> categoryTags, Long sellerId) {
        this.productName = productName;
        this.description = description;
        this.categoryTags = categoryTags;
        this.sellerId = sellerId;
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
        this.categoryTags = categoryTags;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }
}
