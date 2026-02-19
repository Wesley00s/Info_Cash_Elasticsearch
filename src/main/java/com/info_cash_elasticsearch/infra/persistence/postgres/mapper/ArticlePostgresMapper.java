package com.info_cash_elasticsearch.infra.persistence.postgres.mapper;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.infra.persistence.postgres.entity.ArticleEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ArticlePostgresMapper {
    ArticleEntity toEntity(Article domain);
    Article toDomain(ArticleEntity entity);
}