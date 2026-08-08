package com.sk.skala.pointshop.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    DATA_NOT_FOUND(HttpStatus.NOT_FOUND),
    DATA_DUPLICATED(HttpStatus.CONFLICT),
    NOT_AUTHENTICATED(HttpStatus.UNAUTHORIZED),
    INSUFFICIENT_FUNDS(HttpStatus.CONFLICT),
    INSUFFICIENT_QUANTITY(HttpStatus.CONFLICT),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST),
    UNKNOWN_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
