package com.listing.internal.exception;

import com.common.exception.NotFoundException;

public class CategoryNotFoundException extends NotFoundException {
    public CategoryNotFoundException() {
        super("Category Not Found");
    }
}
