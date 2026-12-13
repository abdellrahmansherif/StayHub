package com.listing.internal.web.ListingDto;

import jakarta.validation.constraints.Min;

public record UpdateListingImageRequest(

        @Min(value = 1,
                message = "Sort order must be at least 1")
        Integer sortOrder,

        Boolean isCover

) {}