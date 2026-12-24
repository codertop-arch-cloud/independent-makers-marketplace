package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.independentmakersmarketplace.controller.ProductController;
import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.service.ProductService;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private ProductService productService;

        @Test
        void createReturns201AndResponseDtoWithoutEntity() throws Exception {
                ProductResponse response = new ProductResponse(
                                10L, "Glazed tea mug", "Handmade blue stoneware mug",
                                Set.of("drinkware"), 1L, "Clay Studio");
                when(productService.create(any(ProductCreateRequest.class))).thenReturn(response);

                mockMvc.perform(post("/api/listings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "Glazed tea mug",
                                                  "description": "Handmade blue stoneware mug",
                                                  "categoryTags": ["drinkware"],
                                                  "sellerId": 1
                                                }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(10))
                                .andExpect(jsonPath("$.productName").value("Glazed tea mug"))
                                .andExpect(jsonPath("$.description").value("Handmade blue stoneware mug"))
                                .andExpect(jsonPath("$.categoryTags[0]").value("drinkware"))
                                .andExpect(jsonPath("$.sellerId").value(1))
                                .andExpect(jsonPath("$.sellerShopName").value("Clay Studio"))
                                .andExpect(jsonPath("$.seller").doesNotExist());
        }

        @Test
        void createWithInvalidInputReturns400() throws Exception {
                mockMvc.perform(post("/api/listings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "",
                                                  "description": "   ",
                                                  "categoryTags": [""],
                                                  "sellerId": null
                                                }
                                                """))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void createWithMissingOwnerReturns404() throws Exception {
                when(productService.create(any(ProductCreateRequest.class)))
                                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Seller profile not found with id: 999"));

                mockMvc.perform(post("/api/listings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "Glazed tea mug",
                                                  "description": "Handmade blue stoneware mug",
                                                  "categoryTags": ["drinkware"],
                                                  "sellerId": 999
                                                }
                                                """))
                                .andExpect(status().isNotFound());
        }

        @Test
        void findAllReturnsEmptyListWhenNoProducts() throws Exception {
                when(productService.findAll()).thenReturn(List.of());

                mockMvc.perform(get("/api/listings"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        void findByIdReturnsProductOr404() throws Exception {
                ProductResponse response = new ProductResponse(
                                10L, "Glazed tea mug", "Handmade blue stoneware mug",
                                Set.of("drinkware"), 1L, "Clay Studio");
                when(productService.findById(10L)).thenReturn(response);
                when(productService.findById(999L))
                                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Product not found with id: 999"));

                mockMvc.perform(get("/api/listings/10"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(10))
                                .andExpect(jsonPath("$.sellerId").value(1));

                mockMvc.perform(get("/api/listings/999"))
                                .andExpect(status().isNotFound());
        }

        @Test
        void replaceReturns200WithUpdatedDto() throws Exception {
                ProductResponse response = new ProductResponse(
                                10L, "Matte espresso cup", "Small matte stoneware cup",
                                Set.of("coffee"), 1L, "Clay Studio");
                when(productService.replace(eq(10L), any(ProductReplaceRequest.class))).thenReturn(response);

                mockMvc.perform(put("/api/listings/10")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": "Matte espresso cup",
                                                  "description": "Small matte stoneware cup",
                                                  "categoryTags": ["coffee"],
                                                  "sellerId": 1
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(10))
                                .andExpect(jsonPath("$.productName").value("Matte espresso cup"));
        }

        @Test
        void patchAllowsOmittedAndNullFields() throws Exception {
                ProductResponse response = new ProductResponse(
                                10L, "Glazed tea mug", "Updated stoneware description",
                                Set.of("drinkware"), 1L, "Clay Studio");
                when(productService.patch(eq(10L), any(ProductPatchRequest.class))).thenReturn(response);

                mockMvc.perform(patch("/api/listings/10")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "productName": null,
                                                  "description": "Updated stoneware description"
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.productName").value("Glazed tea mug"))
                                .andExpect(jsonPath("$.description").value("Updated stoneware description"));
        }

        @Test
        void searchByTagReturnsMatchesOrEmptyArray() throws Exception {
                ProductResponse response = new ProductResponse(
                                10L, "Glazed tea mug", "Handmade blue stoneware mug",
                                Set.of("drinkware"), 1L, "Clay Studio");
                when(productService.searchByTag("DRINKWARE")).thenReturn(List.of(response));
                when(productService.searchByTag("unknown")).thenReturn(List.of());

                mockMvc.perform(get("/api/listings/search").param("tag", "DRINKWARE"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].productName").value("Glazed tea mug"));

                mockMvc.perform(get("/api/listings/search").param("tag", "unknown"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        void findByOwnerIdReturnsListingsOr404() throws Exception {
                ProductResponse response = new ProductResponse(
                                10L, "Glazed tea mug", "Handmade blue stoneware mug",
                                Set.of("drinkware"), 1L, "Clay Studio");
                when(productService.findByOwnerId(1L)).thenReturn(List.of(response));
                when(productService.findByOwnerId(999L))
                                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Seller profile not found with id: 999"));

                mockMvc.perform(get("/api/listings/by-owner/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].sellerId").value(1))
                                .andExpect(jsonPath("$[0].sellerShopName").value("Clay Studio"));

                mockMvc.perform(get("/api/listings/by-owner/999"))
                                .andExpect(status().isNotFound());
        }
}
