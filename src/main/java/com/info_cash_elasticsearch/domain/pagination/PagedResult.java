package com.info_cash_elasticsearch.domain.pagination;

import java.util.List;

public record PagedResult<T>(
    List<T> data,
    int currentPage,
    int totalPages,
    long totalElements,
    boolean hasNext
) {
}