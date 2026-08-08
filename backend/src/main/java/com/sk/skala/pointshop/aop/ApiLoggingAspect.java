package com.sk.skala.pointshop.aop;

import com.sk.skala.pointshop.exception.ResponseException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class ApiLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ApiLoggingAspect.class);

    @Around("within(@org.springframework.web.bind.annotation.RestController *)")
    public Object logApi(ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.currentTimeMillis();
        HttpServletRequest request = currentRequest();
        String httpMethod = request == null ? "UNKNOWN" : request.getMethod();
        String requestUri = request == null ? "UNKNOWN" : request.getRequestURI();
        String controllerMethod = joinPoint.getSignature().toShortString();

        try {
            Object result = joinPoint.proceed();
            log.info(
                "[API] {} {} {} elapsed={}ms status=SUCCESS",
                httpMethod,
                requestUri,
                controllerMethod,
                System.currentTimeMillis() - startedAt
            );
            return result;
        } catch (Throwable exception) {
            log.info(
                "[API] {} {} {} elapsed={}ms status=FAIL exception={}",
                httpMethod,
                requestUri,
                controllerMethod,
                System.currentTimeMillis() - startedAt,
                exceptionCode(exception)
            );
            throw exception;
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String exceptionCode(Throwable exception) {
        if (exception instanceof ResponseException responseException) {
            return responseException.getErrorCode().name();
        }
        return exception.getClass().getSimpleName();
    }
}
