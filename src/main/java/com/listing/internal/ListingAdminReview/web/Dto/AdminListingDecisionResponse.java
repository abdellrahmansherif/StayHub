package com.listing.internal.ListingAdminReview.web.Dto;

import com.listing.internal.ListingAdminReview.domain.ListingReview;
import com.listing.internal.ListingAdminReview.domain.ListingReviewDecision;
import com.listing.internal.domain.ListingStatus;

import java.time.Instant;

public record AdminListingDecisionResponse(
Long listingId,
ListingReviewDecision decision,
ListingStatus listingStatus,
Instant reviewedAt
) {
}
