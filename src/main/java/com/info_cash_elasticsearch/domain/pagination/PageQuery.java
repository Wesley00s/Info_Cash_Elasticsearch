package com.info_cash_elasticsearch.domain.pagination;

public record PageQuery(
    int pageNumber,
    int pageSize,
    String sortField,
    String sortDirection
) { }