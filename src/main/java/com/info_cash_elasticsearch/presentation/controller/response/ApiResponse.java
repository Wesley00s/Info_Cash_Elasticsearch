package com.info_cash_elasticsearch.presentation.controller.response;

import java.util.List;

public record ApiResponse<T>(
        List<T> data,
        PaginationResponse pagination
) {
}