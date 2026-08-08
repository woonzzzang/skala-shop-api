package com.sk.skala.pointshop.data.dto;

public record LoginResultDto(
    String customerId,
    String customerName,
    Double customerPoint,
    String profileImageUrl
) {
}
