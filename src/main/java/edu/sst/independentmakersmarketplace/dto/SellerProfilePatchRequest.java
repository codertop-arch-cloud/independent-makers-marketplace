package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

/**
 * Request DTO for partial updates (PATCH) on a seller profile.
 *
 * <p>
 * Null-handling policy: both omitted JSON fields and explicit {@code null}
 * values
 * are treated as unchanged and preserve the existing stored value. Non-null
 * values
 * must still be valid (non-blank strings, valid email format, and no blank
 * category tags).
 * Passing a non-null empty set for {@code makerCategories} clears existing
 * categories.
 * </p>
 */
public class SellerProfilePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Shop name must not be blank")
    private String shopName;

    @Pattern(regexp = ".*\\S.*", message = "Contact email must not be blank")
    @Email(message = "Enter a valid email address")
    private String contactEmail;

    @Pattern(regexp = ".*\\S.*", message = "Shop description must not be blank")
    private String shopDescription;

    private Set<@NotBlank(message = "Maker category cannot be blank") String> makerCategories;

    public SellerProfilePatchRequest() {
    }

    public SellerProfilePatchRequest(String shopName, String contactEmail,
            String shopDescription, Set<String> makerCategories) {
        this.shopName = shopName;
        this.contactEmail = contactEmail;
        this.shopDescription = shopDescription;
        this.makerCategories = makerCategories;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getShopDescription() {
        return shopDescription;
    }

    public void setShopDescription(String shopDescription) {
        this.shopDescription = shopDescription;
    }

    public Set<String> getMakerCategories() {
        return makerCategories;
    }

    public void setMakerCategories(Set<String> makerCategories) {
        this.makerCategories = makerCategories;
    }
}
