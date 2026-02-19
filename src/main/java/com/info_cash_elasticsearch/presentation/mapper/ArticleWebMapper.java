package com.info_cash_elasticsearch.presentation.mapper;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.presentation.controller.request.CreateArticleRequest;
import com.info_cash_elasticsearch.presentation.controller.response.ArticleResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ArticleWebMapper {
    @Mapping(target = "author.id", source = "authorId")
    @Mapping(target = "category.id", source = "categoryId")
    Article toDomain(CreateArticleRequest request);

    @Mapping(source = "author.name", target = "authorName")
    @Mapping(source = "category.name", target = "categoryName")
    ArticleResponse toResponse(Article article);
}