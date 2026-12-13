package com.listing.internal.ListingAdminReview.web.Dto;

import com.listing.internal.domain.ListingStatus;
import com.listing.internal.web.ListingDto.ListingDto;
import com.listing.internal.web.ListingDto.ListingImageResponse;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

// AdminListingDetailsResponse
// GET /api/v1/admin/listings/{id}
// Response: كل تفاصيل listing واحد عشان الـ admin يراجعه
// (الوصف، المكان، الصور، المميزات، السعر)
@Builder
public record AdminListingDetailsResponse(
        Long id,
        UUID hostId,
        ListingStatus status,
        String title,
        String description,
        ListingDto.CategoryResponse category,
        Integer maxGuests,
        Integer bedrooms,
        Integer beds,
        BigDecimal bathrooms,
        ListingDto.LocationResponse location,
        List<ListingDto.AmenityResponse> amenities,
        List<ListingImageResponse> photos,
        ListingDto.PricingResponse pricing,
        ListingDto.PoliciesResponse policies,
        Instant createdAt,
        Instant updatedAt,
        Instant submittedAt,
        Instant publishedAt
) {
}
