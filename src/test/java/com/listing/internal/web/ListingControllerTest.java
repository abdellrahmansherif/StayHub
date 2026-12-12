package com.listing.internal.web;

import com.common.GlobalExceptionHandler;
import com.listing.internal.application.ListingImageService;
import com.listing.internal.application.ListingService;
import com.listing.internal.domain.Amenity;
import com.listing.internal.web.ListingDto.*;
import com.listing.internal.web.ListingDto.ListingDto.ListingResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ListingControllerTest {

    @Mock private ListingService listingService;
    @Mock private ListingImageService listingImageService;

    @InjectMocks
    private ListingController listingController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(listingController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/listings returns 201 and draft response")
    void createDraft() throws Exception {
        when(listingService.createDraft()).thenReturn(
                new CreateListingResponse(1L, "DRAFT", LocalDateTime.of(2026, 1, 1, 10, 0))
        );

        mockMvc.perform(post("/api/v1/listings"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @DisplayName("PATCH /api/v1/listings/{id}/details returns 200")
    void setDetails() throws Exception {
        ListingResponse resp = ListingResponse.builder().id(1L).title("Sunny Loft").status("DRAFT").build();
        when(listingService.setDetails(any(UpdateListingDetailsRequest.class), eq(1L))).thenReturn(resp);

        mockMvc.perform(patch("/api/v1/listings/1/details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Sunny Loft\",\"maxGuests\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Sunny Loft"));
    }

    @Test
    @DisplayName("PATCH /api/v1/listings/{id}/location returns 200")
    void setLocation() throws Exception {
        ListingResponse resp = ListingResponse.builder().id(1L).status("DRAFT").build();
        when(listingService.setLocation(any(UpdateListingLocationRequest.class), eq(1L))).thenReturn(resp);

        mockMvc.perform(patch("/api/v1/listings/1/location")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"areaId\":10,\"latitude\":30.0444,\"longitude\":31.2357}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/listings/amenities returns 200 with amenities")
    void getAmenities() throws Exception {
        when(listingService.getAmenities()).thenReturn(List.of(
                Amenity.builder().id(1L).name("WiFi").icon("wifi").build()
        ));

        mockMvc.perform(get("/api/v1/listings/amenities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("WiFi"));
    }

    @Test
    @DisplayName("PATCH /api/v1/listings/{id}/amenities returns 200")
    void setAmenities() throws Exception {
        when(listingService.setAmenities(eq(1L), any(ListingAmenitiesRequest.class)))
                .thenReturn(List.of(new ListingAmenitiesResponse(1L, "WiFi", "wifi")));

        mockMvc.perform(patch("/api/v1/listings/1/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amenityIds\":[1]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("WiFi"));
    }

    @Test
    @DisplayName("POST /api/v1/listings/{id}/images returns 201")
    void uploadImage() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "pic.png", "image/png", new byte[]{1, 2});
        when(listingImageService.uploadImage(eq(1L), any()))
                .thenReturn(new ListingImageResponse(10L, "https://cdn/1.png", 1, true));

        mockMvc.perform(multipart("/api/v1/listings/1/images").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.url").value("https://cdn/1.png"));
    }

    @Test
    @DisplayName("PATCH /api/v1/listings/{id}/images/{imageId} returns 200")
    void updateImage() throws Exception {
        when(listingImageService.updateImage(eq(1L), eq(10L), any(UpdateListingImageRequest.class)))
                .thenReturn(List.of(new ListingImageResponse(10L, "https://cdn/1.png", 1, true)));

        mockMvc.perform(patch("/api/v1/listings/1/images/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isCover\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isCover").value(true));
    }

    @Test
    @DisplayName("DELETE /api/v1/listings/{id}/images/{imageId} returns 204")
    void deleteImage() throws Exception {
        mockMvc.perform(delete("/api/v1/listings/1/images/10"))
                .andExpect(status().isNoContent());

        verify(listingImageService).deleteImage(1L, 10L);
    }

    @Test
    @DisplayName("PATCH /api/v1/listings/{id}/pricing returns 200")
    void setPricing() throws Exception {
        when(listingService.setPricing(any(UpdateListingPricingRequest.class), eq(1L)))
                .thenReturn(new ListingPricingResponse(new BigDecimal("1000.00"), new BigDecimal("200.00"), "EGP"));

        mockMvc.perform(patch("/api/v1/listings/1/pricing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nightlyPrice\":1000.00,\"securityDeposit\":200.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("EGP"));
    }

    @Test
    @DisplayName("GET /api/v1/listings/{id} returns 200")
    void getListing() throws Exception {
        ListingResponse resp = ListingResponse.builder()
                .id(1L).hostId(UUID.randomUUID()).status("DRAFT").title("My Flat").build();
        when(listingService.getListing(1L)).thenReturn(resp);

        mockMvc.perform(get("/api/v1/listings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("My Flat"));
    }

    @Test
    @DisplayName("GET /api/v1/listings/my-listings returns 200")
    void getMyListings() throws Exception {
        when(listingService.getMyListings()).thenReturn(List.of(
                new ListingSummaryResponse(1L, "My Flat", "DRAFT", null, null, null)
        ));

        mockMvc.perform(get("/api/v1/listings/my-listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("My Flat"));
    }
}
