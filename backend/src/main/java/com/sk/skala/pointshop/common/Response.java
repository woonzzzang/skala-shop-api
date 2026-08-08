package com.sk.skala.pointshop.common;

import com.sk.skala.pointshop.exception.ErrorCode;

public record Response<T>(
    boolean success,
    String code,
    String message,
    T body
) {

    public static <T> Response<T> ok(T body) {
        return new Response<>(true, "OK", "success", body);
    }

    public static Response<Void> ok() {
        return new Response<>(true, "OK", "success", null);
    }

    public static Response<Void> fail(ErrorCode code, String message) {
        return new Response<>(false, code.name(), message, null);
    }
}
