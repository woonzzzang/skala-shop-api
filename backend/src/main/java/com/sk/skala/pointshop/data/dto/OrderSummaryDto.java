package com.sk.skala.pointshop.data.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderSummaryDto(
    Long orderId,
    String orderNumber,
    LocalDateTime orderedAt,
    String status,
    Double totalAmount,
    Integer totalQuantity,
    List<OrderItemDto> items
) {
}
