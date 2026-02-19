package com.info_cash_elasticsearch.domain.port.in;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;

public interface SearchElasticArticleUseCase {
    PagedResult<Article> executeFast(String keyword, String categoryName, String assetTicker, PageQuery pageQuery);
}