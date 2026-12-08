package com.listing.internal.web.ListingDto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public record UpdateListingPricingRequest(

        @DecimalMin(value = "0.00", inclusive = false,
                message = "Nightly price must be greater than zero")
        @Digits(integer = 10, fraction = 2,
                message = "Nightly price must have up to 2 decimal places")
        BigDecimal nightlyPrice,

        @DecimalMin(value = "0.00",
                message = "Security deposit cannot be negative")
        @Digits(integer = 10, fraction = 2,
                message = "Security deposit must have up to 2 decimal places")
        BigDecimal securityDeposit

) {}
