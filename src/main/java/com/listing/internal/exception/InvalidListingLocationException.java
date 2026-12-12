package com.listing.internal.exception;

import com.common.exception.ConflictException;

public class InvalidListingLocationException extends ConflictException {
    /**
     * @param message the message explaining the conflict if anything already exists
     */
    public InvalidListingLocationException(String message) {
        super(message);
    }
}
