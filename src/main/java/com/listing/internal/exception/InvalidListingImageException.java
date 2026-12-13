package com.listing.internal.exception;

import com.common.exception.ConflictException;

public class InvalidListingImageException extends ConflictException {
    /**
     * @param message the message explaining the conflict if anything already exists
     */
    public InvalidListingImageException(String message) {
        super(message);
    }
}
