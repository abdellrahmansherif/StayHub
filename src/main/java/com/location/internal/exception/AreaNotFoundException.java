package com.location.internal.exception;

import com.common.exception.NotFoundException;

public class AreaNotFoundException extends NotFoundException {
    public AreaNotFoundException() {
        super("Area not found");
    }
}
