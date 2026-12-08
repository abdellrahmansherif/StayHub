package com.listing.internal.web.ListingDto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record ListingAmenitiesRequest(
        @NotNull(message = "Amenity IDs are required")
        Set<@NotNull @Positive Long> amenityIds
) {
}
