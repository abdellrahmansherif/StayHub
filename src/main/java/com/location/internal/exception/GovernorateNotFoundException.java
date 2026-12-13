package com.location.internal.exception;

import com.common.exception.NotFoundException;

public class GovernorateNotFoundException extends NotFoundException {
    public GovernorateNotFoundException() {
        super("Governorate not found");
    }
}
