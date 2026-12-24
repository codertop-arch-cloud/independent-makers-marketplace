package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MarketplaceIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        void fullSellerAndProductWorkflow() throws Exception {
                String suffix = UUID.randomUUID().toString().substring(0, 8);
                String email = "clay-" + suffix + "@example.test";
                String sellerTag = "Ceramics-" + suffix;
                String productTag = "Drinkware-" + suffix;

                // Create seller profile
                SellerProfileResponse createdSeller = createSeller(
                                "Clay Studio", email, "Makes ceramic kitchenware", sellerTag);

                // Retrieve seller by ID
                mockMvc.perform(get("/api/profiles/{id}", createdSeller.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(createdSeller.getId()))
                                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                                .andExpect(jsonPath("$.contactEmail").value(email))
                                .andExpect(jsonPath("$.shopDescription").value("Makes ceramic kitchenware"))
                                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder(sellerTag)));

                // Mixed-case tag search on seller profiles
                mockMvc.perform(get("/api/profiles/search").param("tag", sellerTag.toUpperCase()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].id").value(createdSeller.getId()));

                // Existing seller with no listings returns empty array
                mockMvc.perform(get("/api/listings/by-owner/{ownerId}", createdSeller.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());

                // Create product linked to seller
                ProductResponse createdProduct = createProduct(
                                "Glazed tea mug",
                                "Handmade blue stoneware mug",
                                productTag,
                                createdSeller.getId());

                // Retrieve product by ID and verify seller fields (no nested entity)
                mockMvc.perform(get("/api/listings/{id}", createdProduct.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(createdProduct.getId()))
                                .andExpect(jsonPath("$.productName").value("Glazed tea mug"))
                                .andExpect(jsonPath("$.description").value("Handmade blue stoneware mug"))
                                .andExpect(jsonPath("$.categoryTags", containsInAnyOrder(productTag)))
                                .andExpect(jsonPath("$.sellerId").value(createdSeller.getId()))
                                .andExpect(jsonPath("$.sellerShopName").value("Clay Studio"))
                                .andExpect(jsonPath("$.seller").doesNotExist());

                // Mixed-case tag search on products
                mockMvc.perform(get("/api/listings/search").param("tag", productTag.toLowerCase()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].id").value(createdProduct.getId()));

                // Retrieve product by owner ID
                mockMvc.perform(get("/api/listings/by-owner/{ownerId}", createdSeller.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].id").value(createdProduct.getId()))
                                .andExpect(jsonPath("$[0].productName").value("Glazed tea mug"));

                // Empty search results return []
                mockMvc.perform(get("/api/profiles/search").param("tag", "no-such-tag-" + suffix))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());

                mockMvc.perform(get("/api/listings/search").param("tag", "no-such-tag-" + suffix))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        void sellerProfilePutPatchAndDuplicateEmailRules() throws Exception {
                String suffix = UUID.randomUUID().toString().substring(0, 8);
                String email1 = "seller1-" + suffix + "@example.test";
                String email2 = "seller2-" + suffix + "@example.test";

                SellerProfileResponse first = createSeller("Shop One", email1, "First shop", "pottery");
                SellerProfileResponse second = createSeller("Shop Two", email2, "Second shop", "woodwork");

                // Duplicate email on create (case-insensitive) -> 409
                mockMvc.perform(post("/api/profiles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "Duplicate Shop",
                                                  "contactEmail": "%s",
                                                  "shopDescription": "Trying duplicate email",
                                                  "makerCategories": ["glass"]
                                                }
                                                """.formatted(email1.toUpperCase())))
                                .andExpect(status().isConflict());

                // PUT replaces complete editable state while preserving ID and allowing own
                // email
                mockMvc.perform(put("/api/profiles/{id}", first.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "Shop One Replaced",
                                                  "contactEmail": "%s",
                                                  "shopDescription": "Replaced description",
                                                  "makerCategories": ["stoneware", "porcelain"]
                                                }
                                                """.formatted(email1)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(first.getId()))
                                .andExpect(jsonPath("$.shopName").value("Shop One Replaced"))
                                .andExpect(jsonPath("$.shopDescription").value("Replaced description"))
                                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder("stoneware", "porcelain")));

                // PUT colliding with another profile's email -> 409
                mockMvc.perform(put("/api/profiles/{id}", first.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "Collision",
                                                  "contactEmail": "%s",
                                                  "shopDescription": "Should fail",
                                                  "makerCategories": ["stoneware"]
                                                }
                                                """.formatted(email2)))
                                .andExpect(status().isConflict());

                // PATCH updates only supplied fields; omitted and explicit null stay unchanged
                mockMvc.perform(patch("/api/profiles/{id}", first.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": null,
                                                  "shopDescription": "Patched description"
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(first.getId()))
                                .andExpect(jsonPath("$.shopName").value("Shop One Replaced"))
                                .andExpect(jsonPath("$.contactEmail").value(email1))
                                .andExpect(jsonPath("$.shopDescription").value("Patched description"))
                                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder("stoneware", "porcelain")));

                // PATCH colliding with another profile's email -> 409
                mockMvc.perform(patch("/api/profiles/{id}", second.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "contactEmail": "%s"
                                                }
                                                """.formatted(email1)))
                                .andExpect(status().isConflict());
        }

        @Test
        void productPutPatchAndErrorHandling() throws Exception {
                String suffix = UUID.randomUUID().toString().substring(0, 8);
                SellerProfileResponse seller1 = createSeller(
                                "Studio A", "studio-a-" + suffix + "@example.test", "Desc A", "ceramics");
                SellerProfileResponse seller2 = createSeller(
                                "Studio B", "studio-b-" + suffix + "@example.test", "Desc B", "textiles");
                ProductResponse product = createProduct(
                                "Tea bowl", "Hand-built bowl", "tableware", seller1.getId());

                // PUT replaces all fields while preserving ID (including reassigning seller)
                mockMvc.perform(put("/api/listings/{id}", product.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "Woven runner",
                                                  "description": "Natural linen table runner",
                                                  "categoryTags": ["linen", "dining"],
                                                  "sellerId": %d
                                                }
                                                """.formatted(seller2.getId())))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(product.getId()))
                                .andExpect(jsonPath("$.productName").value("Woven runner"))
                                .andExpect(jsonPath("$.description").value("Natural linen table runner"))
                                .andExpect(jsonPath("$.categoryTags", containsInAnyOrder("linen", "dining")))
                                .andExpect(jsonPath("$.sellerId").value(seller2.getId()))
                                .andExpect(jsonPath("$.sellerShopName").value("Studio B"));

                // PATCH preserves omitted and explicit null fields
                mockMvc.perform(patch("/api/listings/{id}", product.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "Handwoven linen runner",
                                                  "description": null,
                                                  "sellerId": null
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(product.getId()))
                                .andExpect(jsonPath("$.productName").value("Handwoven linen runner"))
                                .andExpect(jsonPath("$.description").value("Natural linen table runner"))
                                .andExpect(jsonPath("$.categoryTags", containsInAnyOrder("linen", "dining")))
                                .andExpect(jsonPath("$.sellerId").value(seller2.getId()));

                // Missing profile, product, and owner -> 404
                mockMvc.perform(get("/api/profiles/99999999")).andExpect(status().isNotFound());
                mockMvc.perform(get("/api/listings/99999999")).andExpect(status().isNotFound());
                mockMvc.perform(get("/api/listings/by-owner/99999999")).andExpect(status().isNotFound());
                mockMvc.perform(post("/api/listings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "Orphan mug",
                                                  "description": "No seller exists",
                                                  "categoryTags": ["drinkware"],
                                                  "sellerId": 99999999
                                                }
                                                """))
                                .andExpect(status().isNotFound());

                // Invalid input -> 400
                mockMvc.perform(post("/api/profiles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "   ",
                                                  "contactEmail": "invalid-email",
                                                  "shopDescription": "",
                                                  "makerCategories": []
                                                }
                                                """))
                                .andExpect(status().isBadRequest());

                mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                                .andExpect(status().isBadRequest());
                mockMvc.perform(get("/api/listings/search").param("tag", "   "))
                                .andExpect(status().isBadRequest());
        }

        private SellerProfileResponse createSeller(String shopName, String email,
                        String description, String category) throws Exception {
                MvcResult result = mockMvc.perform(post("/api/profiles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "%s",
                                                  "contactEmail": "%s",
                                                  "shopDescription": "%s",
                                                  "makerCategories": ["%s"]
                                                }
                                                """.formatted(shopName, email, description, category)))
                                .andExpect(status().isCreated())
                                .andReturn();
                return objectMapper.readValue(result.getResponse().getContentAsString(), SellerProfileResponse.class);
        }

        private ProductResponse createProduct(String name, String description,
                        String tag, Long sellerId) throws Exception {
                MvcResult result = mockMvc.perform(post("/api/listings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "%s",
                                                  "description": "%s",
                                                  "categoryTags": ["%s"],
                                                  "sellerId": %d
                                                }
                                                """.formatted(name, description, tag, sellerId)))
                                .andExpect(status().isCreated())
                                .andReturn();
                return objectMapper.readValue(result.getResponse().getContentAsString(), ProductResponse.class);
        }
}
