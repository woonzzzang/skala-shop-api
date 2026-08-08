package com.sk.skala.pointshop.exception;

public class ParameterException extends ResponseException {

    public ParameterException(String message) {
        super(ErrorCode.INVALID_PARAMETER, message);
    }
}
