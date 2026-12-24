package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String shopName = requireNonBlank(request.getShopName(), "Shop name is required");
        String contactEmail = requireNonBlank(request.getContactEmail(), "Contact email is required");
        String shopDescription = requireNonBlank(request.getShopDescription(), "Shop description is required");
        Set<String> makerCategories = normalizeTags(request.getMakerCategories(), "Maker category");

        ensureEmailAvailable(contactEmail, null);

        SellerProfile profile = new SellerProfile(shopName, contactEmail, shopDescription, makerCategories);
        SellerProfile saved = saveProfile(profile, contactEmail);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return sellerProfileRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile existing = getProfileOrThrow(id);

        String shopName = requireNonBlank(request.getShopName(), "Shop name is required");
        String contactEmail = requireNonBlank(request.getContactEmail(), "Contact email is required");
        String shopDescription = requireNonBlank(request.getShopDescription(), "Shop description is required");
        Set<String> makerCategories = normalizeTags(request.getMakerCategories(), "Maker category");

        ensureEmailAvailable(contactEmail, existing.getId());

        existing.setShopName(shopName);
        existing.setContactEmail(contactEmail);
        existing.setShopDescription(shopDescription);
        existing.setMakerCategories(makerCategories);

        SellerProfile saved = saveProfile(existing, contactEmail);
        return toResponse(saved);
    }

    /**
     * Applies a partial update to an existing seller profile.
     * Both omitted fields and explicit {@code null} values leave the existing value unchanged.
     */
    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile existing = getProfileOrThrow(id);

        if (request.getShopName() != null) {
            existing.setShopName(requireNonBlank(request.getShopName(), "Shop name must not be blank"));
        }
        if (request.getContactEmail() != null) {
            String contactEmail = requireNonBlank(request.getContactEmail(), "Contact email must not be blank");
            ensureEmailAvailable(contactEmail, existing.getId());
            existing.setContactEmail(contactEmail);
        }
        if (request.getShopDescription() != null) {
            existing.setShopDescription(requireNonBlank(request.getShopDescription(), "Shop description must not be blank"));
        }
        if (request.getMakerCategories() != null) {
            existing.setMakerCategories(normalizeTags(request.getMakerCategories(), "Maker category"));
        }

        SellerProfile saved = saveProfile(existing, existing.getContactEmail());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "Search tag must not be blank");
        return sellerProfileRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private SellerProfile getProfileOrThrow(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<SellerProfile> existingByEmail = sellerProfileRepository.findByEmailIgnoreCase(email);
        if (existingByEmail.isPresent()
                && (currentProfileId == null || !existingByEmail.get().getId().equals(currentProfileId))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A seller profile with contact email '" + email + "' already exists"
            );
        }
    }

    private SellerProfile saveProfile(SellerProfile profile, String contactEmail) {
        try {
            return sellerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A seller profile with contact email '" + contactEmail + "' already exists",
                    ex
            );
        }
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private Set<String> normalizeTags(Set<String> tags, String label) {
        Set<String> normalized = new LinkedHashSet<>();
        if (tags == null) {
            return normalized;
        }
        for (String tag : tags) {
            normalized.add(requireNonBlank(tag, label + " cannot be blank"));
        }
        return normalized;
    }

    private SellerProfileResponse toResponse(SellerProfile profile) {
        Set<String> categories = profile.getMakerCategories() == null
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(profile.getMakerCategories());
        return new SellerProfileResponse(
                profile.getId(),
                profile.getShopName(),
                profile.getContactEmail(),
                profile.getShopDescription(),
                categories
        );
    }
}
