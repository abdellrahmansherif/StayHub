package com.listing.internal.web.ListingDto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class ListingDto {

    @Builder
    public record ListingResponse(
            Long id,
            UUID hostId,
            String status,
            String title,
            String description,
            CategoryResponse category,
            Integer maxGuests,
            Integer bedrooms,
            Integer beds,
            BigDecimal bathrooms,
            LocationResponse location,
            List<AmenityResponse> amenities,
            List<PhotoResponse> photos,
            PricingResponse pricing,
            PoliciesResponse policies,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime submittedAt,
            LocalDateTime publishedAt
    ) {}

    public record CategoryResponse(
            Long id,
            String name
    ) {}

    public record LocationResponse(
            GovernorateResponse governorate,
            AreaResponse area,
            BigDecimal latitude,
            BigDecimal longitude
    ) {}

    public record GovernorateResponse(
            Long id,
            String name
    ) {}

    public record AreaResponse(
            Long id,
            String name
    ) {}

    public record AmenityResponse(
            Long id,
            String name,
            String icon
    ) {}

    public record PhotoResponse(
            Long id,
            String url,
            Integer sortOrder
    ) {}

    public record PricingResponse(
            BigDecimal nightlyPrice,
            BigDecimal securityDeposit
    ) {}

    public record PoliciesResponse(
            LocalTime checkIn,
            LocalTime checkOut,
            String instructions,
            Boolean cancellationAllowed,
            Integer freeCancellationHours,
            BigDecimal refundPercentage
    ) {}
}
