package com.listing.internal.web.ListingDto;

public record CreateListingResponse(
        Long id,
        String status,
        java.time.LocalDateTime createdAt
) {
}
