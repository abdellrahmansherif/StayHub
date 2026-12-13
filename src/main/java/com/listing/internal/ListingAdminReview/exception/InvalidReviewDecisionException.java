package com.listing.internal.ListingAdminReview.exception;
import com.common.exception.BadRequestException;

public class InvalidReviewDecisionException extends BadRequestException {
    public InvalidReviewDecisionException(String message) {
        super(message);
    }
}
