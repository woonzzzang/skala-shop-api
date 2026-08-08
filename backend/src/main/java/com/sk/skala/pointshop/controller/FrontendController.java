package com.sk.skala.pointshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping({
        "/",
        "/login",
        "/signup",
        "/products",
        "/cart",
        "/checkout",
        "/mypage"
    })
    public String forwardFrontend() {
        return "forward:/index.html";
    }
}
