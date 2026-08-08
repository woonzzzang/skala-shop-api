package com.sk.skala.pointshop.common;

import com.sk.skala.pointshop.tools.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class SessionHandler {

    private final JwtUtil jwtUtil;

    public SessionHandler(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public String getCurrentCustomerId(HttpServletRequest request) {
        return jwtUtil.extractCustomerId(request);
    }
}
