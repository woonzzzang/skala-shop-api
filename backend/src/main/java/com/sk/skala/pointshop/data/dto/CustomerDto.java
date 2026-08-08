package com.sk.skala.pointshop.data.dto;

public record CustomerDto(
    String customerId,
    String customerName,
    Double customerPoint,
    String profileImageUrl
) {
}
