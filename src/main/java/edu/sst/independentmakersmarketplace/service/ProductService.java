package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository,
                          SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        String productName = requireNonBlank(request.getProductName(), "Product name is required");
        String description = requireNonBlank(request.getDescription(), "Product description is required");
        Set<String> categoryTags = normalizeTags(request.getCategoryTags());
        SellerProfile seller = getSellerOrThrow(request.getSellerId());

        Product product = new Product(productName, description, categoryTags, seller);
        Product saved = productRepository.saveAndFlush(product);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getProductOrThrow(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product existing = getProductOrThrow(id);

        String productName = requireNonBlank(request.getProductName(), "Product name is required");
        String description = requireNonBlank(request.getDescription(), "Product description is required");
        Set<String> categoryTags = normalizeTags(request.getCategoryTags());
        SellerProfile seller = getSellerOrThrow(request.getSellerId());

        existing.setProductName(productName);
        existing.setDescription(description);
        existing.setCategoryTags(categoryTags);
        existing.setSeller(seller);

        Product saved = productRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    /**
     * Applies a partial update to an existing product listing.
     * Both omitted fields and explicit {@code null} values leave the existing value unchanged.
     */
    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product existing = getProductOrThrow(id);

        if (request.getProductName() != null) {
            existing.setProductName(requireNonBlank(request.getProductName(), "Product name must not be blank"));
        }
        if (request.getDescription() != null) {
            existing.setDescription(requireNonBlank(request.getDescription(), "Product description must not be blank"));
        }
        if (request.getCategoryTags() != null) {
            existing.setCategoryTags(normalizeTags(request.getCategoryTags()));
        }
        if (request.getSellerId() != null) {
            existing.setSeller(getSellerOrThrow(request.getSellerId()));
        }

        Product saved = productRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "Search tag must not be blank");
        return productRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        if (ownerId == null || !sellerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Seller profile not found with id: " + ownerId
            );
        }
        return productRepository.findByOwner_Id(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));
    }

    private SellerProfile getSellerOrThrow(Long sellerId) {
        if (sellerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seller ID is required");
        }
        return sellerProfileRepository.findById(sellerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + sellerId
                ));
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (tags == null) {
            return normalized;
        }
        for (String tag : tags) {
            normalized.add(requireNonBlank(tag, "Category tag cannot be blank"));
        }
        return normalized;
    }

    private ProductResponse toResponse(Product product) {
        Set<String> tags = product.getCategoryTags() == null
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(product.getCategoryTags());
        SellerProfile seller = product.getSeller();
        return new ProductResponse(
                product.getId(),
                product.getProductName(),
                product.getDescription(),
                tags,
                seller.getId(),
                seller.getShopName()
        );
    }
}
