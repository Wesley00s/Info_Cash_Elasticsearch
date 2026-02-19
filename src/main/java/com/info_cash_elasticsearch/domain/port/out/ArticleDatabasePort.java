package com.info_cash_elasticsearch.domain.port.out;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;

import java.util.List;

public interface ArticleDatabasePort {
    Article save(Article article);
    List<Article> saveAll(List<Article> articles);
    PagedResult<Article> searchHeavy(String keyword, String categoryName, String assetTicker, PageQuery pageQuery);
}
