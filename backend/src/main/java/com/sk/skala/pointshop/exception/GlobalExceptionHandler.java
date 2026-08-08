package com.sk.skala.pointshop.exception;

import com.sk.skala.pointshop.common.Response;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseException.class)
    public ResponseEntity<Response<Void>> handleResponseException(ResponseException exception) {
        ErrorCode code = exception.getErrorCode();
        return ResponseEntity
            .status(code.getStatus())
            .body(Response.fail(code, exception.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Response<Void>> handleValidationException(Exception exception) {
        String message = "Invalid request parameter";
        if (exception instanceof MethodArgumentNotValidException validException) {
            message = validException.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        }
        return ResponseEntity
            .status(ErrorCode.INVALID_PARAMETER.getStatus())
            .body(Response.fail(ErrorCode.INVALID_PARAMETER, message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<Void>> handleUnknownException(Exception exception) {
        return ResponseEntity
            .status(ErrorCode.UNKNOWN_ERROR.getStatus())
            .body(Response.fail(ErrorCode.UNKNOWN_ERROR, "Unexpected server error"));
    }
}
