package edu.sst.independentmakersmarketplace.dto;

import java.util.LinkedHashSet;
import java.util.Set;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String contactEmail;
    private String shopDescription;
    private Set<String> makerCategories;

    public SellerProfileResponse() {
    }

    public SellerProfileResponse(Long id, String shopName, String contactEmail,
            String shopDescription, Set<String> makerCategories) {
        this.id = id;
        this.shopName = shopName;
        this.contactEmail = contactEmail;
        this.shopDescription = shopDescription;
        this.makerCategories = makerCategories == null ? new LinkedHashSet<>() : new LinkedHashSet<>(makerCategories);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        this.makerCategories = makerCategories == null ? new LinkedHashSet<>() : new LinkedHashSet<>(makerCategories);
    }
}
