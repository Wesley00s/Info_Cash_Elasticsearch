package com.info_cash_elasticsearch.infra.persistence.postgres.repository;

import com.info_cash_elasticsearch.infra.persistence.postgres.entity.ArticleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataArticleRepo extends JpaRepository<ArticleEntity, Long> {

    @Query("""
        SELECT a FROM ArticleEntity a
        JOIN FETCH a.author au\s
        JOIN FETCH a.category c\s
        JOIN a.assets ast
        WHERE c.name = :categoryName
          AND ast.ticker = :assetTicker
          AND a.content ILIKE CONCAT('%', :keyword, '%')
       \s""")
    Page<ArticleEntity> findArticlesWithHeavySearch(
            @Param("categoryName") String categoryName,
            @Param("assetTicker") String assetTicker,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
