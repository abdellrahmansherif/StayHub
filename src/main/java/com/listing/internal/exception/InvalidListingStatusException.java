package com.listing.internal.exception;

import com.common.exception.ConflictException;

public class InvalidListingStatusException extends ConflictException {

    public InvalidListingStatusException() {
        super("Listing can only be edited when its status is DRAFT or NEEDS_CHANGES");
    }
}
