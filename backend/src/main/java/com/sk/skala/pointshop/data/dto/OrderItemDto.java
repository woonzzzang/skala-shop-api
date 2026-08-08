package com.sk.skala.pointshop.data.dto;

public record OrderItemDto(
    Long productId,
    String productName,
    Double productPrice,
    Integer quantity,
    String productImageUrl,
    String productCategory
) {
}
