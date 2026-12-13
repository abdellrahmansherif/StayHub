package com.listing.internal.ListingAdminReview.exception;

import com.common.exception.ConflictException;

public class ListingNotPendingReviewException extends ConflictException {
    public ListingNotPendingReviewException() {
        super("Listing is not in PENDING_REVIEW status");
    }
}
