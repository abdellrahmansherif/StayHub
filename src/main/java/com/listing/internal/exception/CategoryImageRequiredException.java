package com.listing.internal.exception;

import com.common.exception.BadRequestException;

public class CategoryImageRequiredException extends BadRequestException {

    public CategoryImageRequiredException() {
        super("Category image is required");
    }
}