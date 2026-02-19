package com.info_cash_elasticsearch.presentation.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record CreateArticleRequest(
        @NotBlank String title,
        @NotBlank String content,
        @NotNull Long authorId,
        @NotNull Long categoryId,
        Set<Long> assetIds
) {}