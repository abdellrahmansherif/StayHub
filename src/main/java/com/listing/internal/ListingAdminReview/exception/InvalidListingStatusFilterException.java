package com.listing.internal.ListingAdminReview.exception;

import com.common.exception.BadRequestException;

public class InvalidListingStatusFilterException extends BadRequestException {
    public InvalidListingStatusFilterException(String status) {
        super("Invalid listing status: " + status);
    }
}
