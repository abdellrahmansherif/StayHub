package com.listing.internal.web;

import com.listing.internal.application.ListingService;
import com.listing.internal.application.ListingImageService;
import com.listing.internal.domain.Listing;
import com.listing.internal.web.ListingDto.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/listings")
public class ListingController {

    private final ListingService listingService;
    private final ListingImageService listingImageService;

    @PostMapping
    public ResponseEntity<CreateListingResponse> createDraft() {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listingService.createDraft());
    }

    @PatchMapping("/{id}/details")
    public ResponseEntity<?> setDetails(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingDetailsRequest request
    ) {
        return ResponseEntity.ok(
                listingService.setDetails(request, id)
        );
    }

    @PatchMapping("/{id}/location")
    public ResponseEntity<?> setLocation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingLocationRequest request
    ) {
        return ResponseEntity.ok(
                listingService.setLocation(request, id)
        );
    }

    @GetMapping("/amenities")
    public ResponseEntity<?> getAmenities() {

        return ResponseEntity.ok(
                listingService.getAmenities()
        );
    }

    @PatchMapping("/{id}/amenities")
    public ResponseEntity<?> setAmenities(
            @PathVariable Long id,
            @Valid @RequestBody ListingAmenitiesRequest request
    ) {
        return ResponseEntity.ok(
                listingService.setAmenities(id, request)
        );
    }

    @PostMapping(
            value = "/{id}/images",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ListingImageResponse> uploadImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listingImageService.uploadImage(id, image));
    }

    @PatchMapping("/{id}/images/{imageId}")
    public ResponseEntity<List<ListingImageResponse>> updateImage(
            @PathVariable Long id,
            @PathVariable Long imageId,
            @Valid @RequestBody UpdateListingImageRequest request
    ) {
        return ResponseEntity.ok(
                listingImageService.updateImage(id, imageId, request)
        );
    }

    @DeleteMapping("/{id}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long id,
            @PathVariable Long imageId
    ) {
        listingImageService.deleteImage(id, imageId);

        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{id}/pricing")
    public ResponseEntity<ListingPricingResponse> setPricing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingPricingRequest request) {

        return ResponseEntity.ok(listingService.setPricing(request, id));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ListingDto.ListingResponse>getListing(
            @PathVariable Long id
    )
    {
        return ResponseEntity.ok(listingService.getListing(id));
    }

    @GetMapping("/my-listings")
    public ResponseEntity<List<ListingSummaryResponse>> getMyListings() {

        return ResponseEntity.ok(listingService.getMyListings());
    }
}