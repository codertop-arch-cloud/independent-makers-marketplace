package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

/**
 * Request DTO for partial updates (PATCH) on a product listing.
 *
 * <p>
 * Null-handling policy: both omitted JSON fields and explicit {@code null}
 * values
 * are treated as unchanged and preserve the existing stored value. Non-null
 * values
 * must still be valid (non-blank strings and no blank category tags).
 * Passing a non-null empty set for {@code categoryTags} clears existing tags.
 * </p>
 */
public class ProductPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Product name must not be blank")
    private String productName;

    @Pattern(regexp = ".*\\S.*", message = "Product description must not be blank")
    private String description;

    private Set<@NotBlank(message = "Category tag cannot be blank") String> categoryTags;

    private Long sellerId;

    public ProductPatchRequest() {
    }

    public ProductPatchRequest(String productName, String description,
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
