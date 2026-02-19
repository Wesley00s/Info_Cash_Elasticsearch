package com.info_cash_elasticsearch.domain.port.out;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;

public interface ArticleElasticSearchPort {
    PagedResult<Article> searchFast(String keyword, String categoryName, String assetTicker, PageQuery pageQuery);
}