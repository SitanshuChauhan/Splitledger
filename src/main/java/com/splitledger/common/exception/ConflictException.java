package com.splitledger.common.exception;

import org.springframework.http.HttpStatus;

/** HTTP 409 - the request clashes with existing data (e.g. email already used). */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
