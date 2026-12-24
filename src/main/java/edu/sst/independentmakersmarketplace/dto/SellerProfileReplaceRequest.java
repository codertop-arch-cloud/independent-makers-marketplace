package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Set;

public class SellerProfileReplaceRequest {

    @NotBlank(message = "Shop name is required")
    private String shopName;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Enter a valid email address")
    private String contactEmail;

    @NotBlank(message = "Shop description is required")
    private String shopDescription;

    private Set<@NotBlank(message = "Maker category cannot be blank") String> makerCategories = new HashSet<>();

    public SellerProfileReplaceRequest() {
    }

    public SellerProfileReplaceRequest(String shopName, String contactEmail,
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
