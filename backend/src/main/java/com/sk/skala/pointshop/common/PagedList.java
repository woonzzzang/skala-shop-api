package com.sk.skala.pointshop.common;

import java.util.List;

public record PagedList<T>(
    List<T> items,
    int offset,
    int count,
    long totalElements,
    int totalPages
) {
}
