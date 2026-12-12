package com.listing.internal.exception;

import com.common.exception.NotFoundException;

public class ListingNotFoundException extends NotFoundException {

    public ListingNotFoundException(Long listingId) {
        super("Listing with ID " + listingId + " was not found");
    }
}
