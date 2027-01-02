package com.splitledger.common.exception;

import org.springframework.http.HttpStatus;

/** HTTP 403 - we know who you are, but you are not allowed to do this. */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
