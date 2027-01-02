package com.splitledger.common.exception;

import org.springframework.http.HttpStatus;

/** HTTP 400 - the request breaks a business rule. */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
