package com.listing.internal.exception;

import com.common.exception.ConflictException;

public class CategoryAlreadyExistsException extends ConflictException {

    public CategoryAlreadyExistsException(String name) {
        super("Category already exists: " + name);
    }
}