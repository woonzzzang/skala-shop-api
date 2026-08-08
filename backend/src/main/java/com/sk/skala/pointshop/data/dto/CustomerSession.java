package com.sk.skala.pointshop.data.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerSession {

    @NotBlank
    private String customerId;

    private String customerName;

    @NotBlank
    private String customerPassword;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPassword() {
        return customerPassword;
    }

    public void setCustomerPassword(String customerPassword) {
        this.customerPassword = customerPassword;
    }
}
