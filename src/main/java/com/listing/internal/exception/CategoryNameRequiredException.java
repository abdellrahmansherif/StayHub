package com.listing.internal.exception;

import com.common.exception.BadRequestException;

public class CategoryNameRequiredException extends BadRequestException {

    public CategoryNameRequiredException() {
        super("Category name is required");
    }
}
