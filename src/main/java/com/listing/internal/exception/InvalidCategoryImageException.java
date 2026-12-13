package com.listing.internal.exception;

import com.common.exception.BadRequestException;

public class InvalidCategoryImageException extends BadRequestException {

    public InvalidCategoryImageException() {
        super("Only image files are allowed");
    }
}