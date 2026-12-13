package com.listing.internal.ListingAdminReview.web.Dto;

import com.listing.internal.domain.ListingStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminListingSummaryResponse(
        Long id,
        UUID hostId,
        String title,
        String categoryName,
        ListingStatus status,
        String coverImageUrl,
        Instant submittedAt
) {
}
