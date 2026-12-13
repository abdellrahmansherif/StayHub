package com.listing.internal.exception;

import com.common.exception.ForbiddenException;

public class ListingOwnershipException extends ForbiddenException {

    public ListingOwnershipException() {
        super("You do not have permission to modify this listing");
    }
}
