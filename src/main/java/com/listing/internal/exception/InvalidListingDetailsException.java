package com.common.exception;

public class InvalidListingDetailsException extends BadRequestException {

    public InvalidListingDetailsException(String message) {
        super(message);
    }
}
