package com.sk.skala.pointshop.data.dto;

import java.util.List;

public record CheckoutRequest(
    List<OrderRequest> items
) {
}
