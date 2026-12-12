package com.listing.internal.exception;

import lombok.Getter;
import java.util.List;

@Getter
public class IncompleteListingException extends RuntimeException {

    private final List<String> missing;

    public IncompleteListingException(List<String> missing) {
        super("Listing is incomplete");
        this.missing = List.copyOf(missing);
    }
}