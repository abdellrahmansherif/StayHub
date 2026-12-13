package com.listing.internal.web.ListingDto;

import java.math.BigDecimal;

public record ListingPricingResponse(

        BigDecimal nightlyPrice,
        BigDecimal securityDeposit,
        String currency

) {}
