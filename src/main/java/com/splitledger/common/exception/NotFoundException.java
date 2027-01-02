package com.splitledger.common.exception;

import org.springframework.http.HttpStatus;

/** HTTP 404 - the thing asked for does not exist. */
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
