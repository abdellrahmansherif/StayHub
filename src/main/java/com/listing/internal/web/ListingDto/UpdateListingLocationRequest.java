package com.listing.internal.web.ListingDto;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateListingLocationRequest(

        @NotNull(message = "Area ID is required")
        @Positive(message = "Area ID must be positive")
        Long areaId,

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
        @DecimalMax(value = "90.0", message = "Latitude must not exceed 90")
        @Digits(integer = 2, fraction = 7,
                message = "Latitude must have at most 7 decimal places")
        BigDecimal latitude,

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
        @DecimalMax(value = "180.0", message = "Longitude must not exceed 180")
        @Digits(integer = 3, fraction = 7,
                message = "Longitude must have at most 7 decimal places")
        BigDecimal longitude

) {}
