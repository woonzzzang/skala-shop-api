package com.sk.skala.pointshop.data.dto;

import java.util.List;

public record OrderListDto(
    String customerId,
    String customerName,
    Double customerPoint,
    String profileImageUrl,
    List<OrderItemDto> products,
    List<OrderSummaryDto> orders
) {
}
