package com.listing.internal.web.ListingDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ListingSummaryResponse(
        Long id,
        String title,
        String status,
        String coverImageUrl,
        BigDecimal nightlyPrice,
        LocalDateTime updatedAt
) {}
