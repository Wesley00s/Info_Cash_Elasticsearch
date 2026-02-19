package com.info_cash_elasticsearch.infra.search.elasticsearch.repository;

import com.info_cash_elasticsearch.infra.search.elasticsearch.document.ArticleDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ElasticArticleRepo extends ElasticsearchRepository<ArticleDocument, Long> {
}