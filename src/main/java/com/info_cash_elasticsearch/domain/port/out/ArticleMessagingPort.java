package com.info_cash_elasticsearch.domain.port.out;

import com.info_cash_elasticsearch.domain.model.Article;

import java.util.List;

public interface ArticleMessagingPort {
    void publishArticleCreated(Article article);
    void publishArticlesBatch(List<Article> articles);
}