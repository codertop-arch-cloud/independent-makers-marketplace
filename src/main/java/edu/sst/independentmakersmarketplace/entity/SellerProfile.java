
package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "seller_profiles")
public class SellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Shop name is required")
    @Column(nullable = false)
    private String shopName;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Enter a valid email address")
    @Column(nullable = false, unique = true)
    private String contactEmail;

    @NotBlank(message = "Shop description is required")
    @Column(nullable = false)
    private String shopDescription;

    @ElementCollection
    @CollectionTable(name = "seller_maker_categories", joinColumns = @JoinColumn(name = "seller_id"))
    @Column(name = "category")
    private Set<String> makerCategories = new HashSet<>();

    public SellerProfile() {
    }

    public SellerProfile(String shopName, String contactEmail,
            String shopDescription, Set<String> makerCategories) {
        this.shopName = shopName;
        this.contactEmail = contactEmail;
        this.shopDescription = shopDescription;
        this.makerCategories = makerCategories;
    }

    public Long getId() {
        return id;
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
