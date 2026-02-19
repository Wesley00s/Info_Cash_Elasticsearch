package com.info_cash_elasticsearch.infra.persistence.postgres.adapter;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;
import com.info_cash_elasticsearch.domain.port.out.ArticleDatabasePort;
import com.info_cash_elasticsearch.infra.persistence.postgres.entity.ArticleEntity;
import com.info_cash_elasticsearch.infra.persistence.postgres.mapper.ArticlePostgresMapper;
import com.info_cash_elasticsearch.infra.persistence.postgres.repository.SpringDataArticleRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ArticlePostgresAdapter implements ArticleDatabasePort {
    private final SpringDataArticleRepo repository;
    private final ArticlePostgresMapper mapper;

    @Override
    public Article save(Article article) {
        ArticleEntity entity = mapper.toEntity(article);
        ArticleEntity savedEntity = repository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public List<Article> saveAll(List<Article> articles) {
        List<ArticleEntity> entities = articles.stream().map(mapper::toEntity).toList();
        List<ArticleEntity> savedEntities = repository.saveAll(entities);
        return savedEntities.stream().map(mapper::toDomain).toList();
    }

    @Override
    public PagedResult<Article> searchHeavy(String keyword, String categoryName, String assetTicker, PageQuery pageQuery) {

        Sort sort = Sort.unsorted();
        if (pageQuery.sortField() != null && !pageQuery.sortField().isEmpty()) {
            Sort.Direction direction = "DESC".equalsIgnoreCase(pageQuery.sortDirection())
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            sort = Sort.by(direction, pageQuery.sortField());
        }

        int springPage = Math.max(0, pageQuery.pageNumber() - 1);
        PageRequest springPageRequest = PageRequest.of(springPage, pageQuery.pageSize(), sort);

        Page<ArticleEntity> page = repository.findArticlesWithHeavySearch(
                categoryName,
                assetTicker,
                keyword,
                springPageRequest
        );

        List<Article> domainArticles = page.getContent().stream()
                .map(mapper::toDomain)
                .toList();

        return new PagedResult<>(
                domainArticles,
                page.getNumber() + 1, page.getTotalPages(),
                page.getTotalElements(),
                page.hasNext()
        );
    }
}