package com.info_cash_elasticsearch.presentation.controller.response;

import java.time.Instant;

public record ArticleResponse(
        Long id,
        String title,
        String content,
        Instant publishedAt,
        String authorName,
        String categoryName
) {}