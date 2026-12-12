package com.listing.internal.web.ListingDto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateListingDetailsRequest(

        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        String description,

        @Positive(message = "Category ID must be positive")
        Long categoryId,

        @Min(value = 1, message = "Maximum guests must be at least 1")
        Integer maxGuests,

        @Min(value = 0, message = "Bedrooms cannot be negative")
        Integer bedrooms,

        @Min(value = 1, message = "Beds must be at least 1")
        Integer beds,

        @Digits(integer = 3, fraction = 1,
                message = "Bathrooms must have at most one decimal place")
        @DecimalMin(value = "0.0", message = "Bathrooms cannot be negative")
        BigDecimal bathrooms

) {}
