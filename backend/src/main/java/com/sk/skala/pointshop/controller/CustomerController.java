package com.sk.skala.pointshop.controller;

import com.sk.skala.pointshop.common.PagedList;
import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.common.SessionHandler;
import com.sk.skala.pointshop.data.dto.CheckoutRequest;
import com.sk.skala.pointshop.data.dto.CustomerDto;
import com.sk.skala.pointshop.data.dto.CustomerSession;
import com.sk.skala.pointshop.data.dto.LoginResultDto;
import com.sk.skala.pointshop.data.dto.OrderListDto;
import com.sk.skala.pointshop.data.dto.OrderRequest;
import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ResponseException;
import com.sk.skala.pointshop.service.CustomerService;
import com.sk.skala.pointshop.tools.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final JwtUtil jwtUtil;
    private final SessionHandler sessionHandler;

    public CustomerController(CustomerService customerService, JwtUtil jwtUtil, SessionHandler sessionHandler) {
        this.customerService = customerService;
        this.jwtUtil = jwtUtil;
        this.sessionHandler = sessionHandler;
    }

    @GetMapping({"", "/list"})
    public Response<PagedList<CustomerDto>> getCustomers(
        @RequestParam(defaultValue = "0") int offset,
        @RequestParam(defaultValue = "10") int count
    ) {
        return customerService.getAllCustomers(offset, count);
    }

    @GetMapping("/{customerId}")
    public Response<OrderListDto> getCustomer(@PathVariable String customerId, HttpServletRequest request) {
        String currentCustomerId = sessionHandler.getCurrentCustomerId(request);
        if (!currentCustomerId.equals(customerId)) {
            throw new ResponseException(ErrorCode.NOT_AUTHENTICATED, "Cannot access another customer");
        }
        return customerService.getCustomerById(customerId);
    }

    @GetMapping("/name/{customerName}")
    public Response<CustomerDto> getCustomerByName(@PathVariable String customerName) {
        return customerService.getCustomerByName(customerName);
    }

    @PostMapping
    public Response<LoginResultDto> createCustomer(@Valid @RequestBody CustomerSession session) {
        return customerService.createCustomer(session);
    }

    @PostMapping("/login")
    public Response<LoginResultDto> loginCustomer(
        @Valid @RequestBody CustomerSession session,
        HttpServletResponse servletResponse
    ) {
        Response<LoginResultDto> response = customerService.loginCustomer(session);
        String token = jwtUtil.createToken(response.body().customerId());
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, jwtUtil.createAccessCookie(token).toString());
        return response;
    }

    @PostMapping("/logout")
    public Response<Void> logout(HttpServletRequest request, HttpServletResponse servletResponse) {
        sessionHandler.getCurrentCustomerId(request);
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, jwtUtil.createExpiredCookie().toString());
        return Response.ok();
    }

    @PostMapping("/order")
    public Response<OrderListDto> placeOrder(
        @Valid @RequestBody OrderRequest order,
        HttpServletRequest request
    ) {
        String currentCustomerId = sessionHandler.getCurrentCustomerId(request);
        return customerService.placeOrder(currentCustomerId, order);
    }

    @PostMapping("/orders")
    public Response<OrderListDto> placeOrder(
        @Valid @RequestBody CheckoutRequest checkout,
        HttpServletRequest request
    ) {
        String currentCustomerId = sessionHandler.getCurrentCustomerId(request);
        return customerService.placeOrder(currentCustomerId, checkout);
    }

    @PostMapping("/cancel")
    public Response<OrderListDto> cancelOrder(
        @Valid @RequestBody OrderRequest order,
        HttpServletRequest request
    ) {
        String currentCustomerId = sessionHandler.getCurrentCustomerId(request);
        return customerService.cancelOrder(currentCustomerId, order);
    }

    @PostMapping("/orders/{orderId}/cancel")
    public Response<OrderListDto> cancelPurchaseOrder(
        @PathVariable Long orderId,
        HttpServletRequest request
    ) {
        String currentCustomerId = sessionHandler.getCurrentCustomerId(request);
        return customerService.cancelPurchaseOrder(currentCustomerId, orderId);
    }

    @PutMapping
    public Response<CustomerDto> updateCustomer(@RequestBody CustomerDto customer) {
        return customerService.updateCustomer(customer);
    }

    @DeleteMapping("/{customerId}")
    public Response<Void> deleteCustomer(@PathVariable String customerId) {
        return customerService.deleteCustomer(customerId);
    }
}
