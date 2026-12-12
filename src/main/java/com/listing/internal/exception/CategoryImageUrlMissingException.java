package com.listing.internal.exception;

import com.common.exception.ApplicationException;

public class CategoryImageUrlMissingException extends ApplicationException {

    public CategoryImageUrlMissingException() {
        super("Cloudinary did not return an image URL");
    }
}