package com.sk.skala.pointshop.exception;

public class ResponseException extends RuntimeException {

    private final ErrorCode errorCode;

    public ResponseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
