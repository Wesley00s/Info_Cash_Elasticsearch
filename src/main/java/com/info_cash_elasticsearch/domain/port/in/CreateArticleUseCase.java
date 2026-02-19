package com.info_cash_elasticsearch.domain.port.in;

import com.info_cash_elasticsearch.domain.model.Article;

public interface CreateArticleUseCase {
    Article execute(Article article);
}
