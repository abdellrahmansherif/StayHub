package com.listing.internal.web.ListingDto;


public record ListingImageResponse(
        Long id,
        String url,
        Integer sortOrder,
        boolean isCover
) {}
