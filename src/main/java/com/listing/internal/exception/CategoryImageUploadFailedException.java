package com.listing.internal.exception;


import com.common.exception.ApplicationException;

public class CategoryImageUploadFailedException extends ApplicationException {

    public CategoryImageUploadFailedException(Throwable cause) {
        super("Failed to upload category image to Cloudinary");
    }
}