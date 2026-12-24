package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.independentmakersmarketplace.controller.SellerProfileController;
import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;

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

@WebMvcTest(SellerProfileController.class)
class SellerProfileControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private SellerProfileService sellerProfileService;

        @Test
        void createReturns201AndResponseDto() throws Exception {
                SellerProfileResponse response = new SellerProfileResponse(
                                1L, "Clay Studio", "clay@example.test",
                                "Makes ceramic kitchenware", Set.of("ceramics"));
                when(sellerProfileService.create(any(SellerProfileCreateRequest.class))).thenReturn(response);

                mockMvc.perform(post("/api/profiles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "Clay Studio",
                                                  "contactEmail": "clay@example.test",
                                                  "shopDescription": "Makes ceramic kitchenware",
                                                  "makerCategories": ["ceramics"]
                                                }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                                .andExpect(jsonPath("$.contactEmail").value("clay@example.test"))
                                .andExpect(jsonPath("$.shopDescription").value("Makes ceramic kitchenware"))
                                .andExpect(jsonPath("$.makerCategories[0]").value("ceramics"));
        }

        @Test
        void createWithInvalidInputReturns400() throws Exception {
                mockMvc.perform(post("/api/profiles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "",
                                                  "contactEmail": "not-an-email",
                                                  "shopDescription": "",
                                                  "makerCategories": ["   "]
                                                }
                                                """))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void createWithDuplicateEmailReturns409() throws Exception {
                when(sellerProfileService.create(any(SellerProfileCreateRequest.class)))
                                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                                                "A seller profile with contact email 'clay@example.test' already exists"));

                mockMvc.perform(post("/api/profiles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "Clay Studio",
                                                  "contactEmail": "clay@example.test",
                                                  "shopDescription": "Makes ceramic kitchenware",
                                                  "makerCategories": ["ceramics"]
                                                }
                                                """))
                                .andExpect(status().isConflict());
        }

        @Test
        void findAllReturnsEmptyListWhenNoProfiles() throws Exception {
                when(sellerProfileService.findAll()).thenReturn(List.of());

                mockMvc.perform(get("/api/profiles"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        void findByIdReturnsProfileOr404() throws Exception {
                SellerProfileResponse response = new SellerProfileResponse(
                                1L, "Clay Studio", "clay@example.test",
                                "Makes ceramic kitchenware", Set.of("ceramics"));
                when(sellerProfileService.findById(1L)).thenReturn(response);
                when(sellerProfileService.findById(999L))
                                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Seller profile not found with id: 999"));

                mockMvc.perform(get("/api/profiles/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.shopName").value("Clay Studio"));

                mockMvc.perform(get("/api/profiles/999"))
                                .andExpect(status().isNotFound());
        }

        @Test
        void replaceReturns200WithUpdatedDto() throws Exception {
                SellerProfileResponse response = new SellerProfileResponse(
                                1L, "Stoneware Studio", "stoneware@example.test",
                                "Hand-thrown stoneware", Set.of("stoneware"));
                when(sellerProfileService.replace(eq(1L), any(SellerProfileReplaceRequest.class))).thenReturn(response);

                mockMvc.perform(put("/api/profiles/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "Stoneware Studio",
                                                  "contactEmail": "stoneware@example.test",
                                                  "shopDescription": "Hand-thrown stoneware",
                                                  "makerCategories": ["stoneware"]
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.shopName").value("Stoneware Studio"))
                                .andExpect(jsonPath("$.contactEmail").value("stoneware@example.test"));
        }

        @Test
        void patchAllowsOmittedAndNullFields() throws Exception {
                SellerProfileResponse response = new SellerProfileResponse(
                                1L, "Clay Studio", "clay@example.test",
                                "Updated description", Set.of("ceramics"));
                when(sellerProfileService.patch(eq(1L), any(SellerProfilePatchRequest.class))).thenReturn(response);

                mockMvc.perform(patch("/api/profiles/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": null,
                                                  "shopDescription": "Updated description"
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                                .andExpect(jsonPath("$.shopDescription").value("Updated description"));
        }

        @Test
        void patchWithBlankFieldReturns400() throws Exception {
                mockMvc.perform(patch("/api/profiles/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "shopName": "   "
                                                }
                                                """))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void searchByTagReturnsMatchesOrEmptyArray() throws Exception {
                SellerProfileResponse response = new SellerProfileResponse(
                                1L, "Clay Studio", "clay@example.test",
                                "Makes ceramic kitchenware", Set.of("ceramics"));
                when(sellerProfileService.searchByTag("CeRaMiCs")).thenReturn(List.of(response));
                when(sellerProfileService.searchByTag("unknown")).thenReturn(List.of());

                mockMvc.perform(get("/api/profiles/search").param("tag", "CeRaMiCs"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].shopName").value("Clay Studio"));

                mockMvc.perform(get("/api/profiles/search").param("tag", "unknown"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());
        }
}
