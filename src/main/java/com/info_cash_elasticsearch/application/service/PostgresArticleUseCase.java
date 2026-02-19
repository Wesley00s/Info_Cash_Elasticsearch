package com.info_cash_elasticsearch.application.service;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;
import com.info_cash_elasticsearch.domain.port.in.CreateArticleUseCase;
import com.info_cash_elasticsearch.domain.port.in.SearchPostgresArticleUseCase;
import com.info_cash_elasticsearch.domain.port.in.SearchElasticArticleUseCase;
import com.info_cash_elasticsearch.domain.port.out.ArticleDatabasePort;
import com.info_cash_elasticsearch.domain.port.out.ArticleMessagingPort;
import com.info_cash_elasticsearch.domain.port.out.ArticleElasticSearchPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostgresArticleUseCase implements CreateArticleUseCase, SearchPostgresArticleUseCase, SearchElasticArticleUseCase {
    private final ArticleDatabasePort databasePort;
    private final ArticleElasticSearchPort elasticSearchPort;
    private final ArticleMessagingPort messagingPort;

    @Override
    public Article execute(Article article) {
        Article savedArticle = databasePort.save(article);
        messagingPort.publishArticleCreated(savedArticle);
        return savedArticle;
    }

    @Transactional
    public void executeBatch(List<Article> articles) {
        List<Article> savedArticles = databasePort.saveAll(articles);
        messagingPort.publishArticlesBatch(savedArticles);
    }

    @Override
    public PagedResult<Article> execute(String keyword, String categoryName, String assetTicker, PageQuery pageQuery) {
        if (pageQuery.pageSize() > 100) {
            pageQuery = new PageQuery(pageQuery.pageNumber(), 100, pageQuery.sortField(), pageQuery.sortDirection());
        }

        return databasePort.searchHeavy(
                keyword,
                categoryName,
                assetTicker,
                pageQuery
        );
    }

    @Override
    public PagedResult<Article> executeFast(String keyword, String categoryName, String assetTicker, PageQuery pageQuery) {
        if (pageQuery.pageSize() > 100) {
            pageQuery = new PageQuery(pageQuery.pageNumber(), 100, pageQuery.sortField(), pageQuery.sortDirection());
        }
        return elasticSearchPort.searchFast(keyword, categoryName, assetTicker, pageQuery);
    }
}
