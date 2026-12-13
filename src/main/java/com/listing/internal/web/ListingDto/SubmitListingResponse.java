package com.listing.internal.web.ListingDto;

import java.time.Instant;

public record SubmitListingResponse(
        Long id,
        String status,
        Instant submittedAt
) {}
