package com.listing.internal.exception;

import com.common.exception.NotFoundException;

public class ListingImageNotFoundException extends NotFoundException {
    public ListingImageNotFoundException(String message) {
        super(message);
    }
}
