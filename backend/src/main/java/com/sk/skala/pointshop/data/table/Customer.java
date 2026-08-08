package com.sk.skala.pointshop.data.table;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @Column(name = "customer_id", nullable = false, length = 60)
    private String customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_password", nullable = false)
    private String customerPassword;

    @Column(name = "customer_point", nullable = false)
    private Double customerPoint;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    public Customer() {
    }

    public Customer(String customerId, String customerName, String customerPassword, Double customerPoint) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerPassword = customerPassword;
        this.customerPoint = customerPoint;
    }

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

    public Double getCustomerPoint() {
        return customerPoint;
    }

    public void setCustomerPoint(Double customerPoint) {
        this.customerPoint = customerPoint;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
