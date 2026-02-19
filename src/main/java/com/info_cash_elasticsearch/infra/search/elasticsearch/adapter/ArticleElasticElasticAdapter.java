package com.info_cash_elasticsearch.infra.search.elasticsearch.adapter;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;
import com.info_cash_elasticsearch.domain.port.out.ArticleElasticSearchPort;
import com.info_cash_elasticsearch.infra.search.elasticsearch.document.ArticleDocument;
import com.info_cash_elasticsearch.infra.search.elasticsearch.mapper.ArticleElasticMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHitSupport;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.SearchPage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ArticleElasticElasticAdapter implements ArticleElasticSearchPort {

    private final ElasticsearchOperations elasticsearchOperations;
    private final ArticleElasticMapper mapper;

    @Override
    public PagedResult<Article> searchFast(String keyword, String categoryName, String assetTicker, PageQuery pageQuery) {
        BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

        if (keyword != null && !keyword.isBlank()) {
            boolQueryBuilder.must(m -> m.multiMatch(mm -> mm
                    .fields("title", "content")
                    .query(keyword)
            ));
        }

        if (categoryName != null && !categoryName.isBlank()) {
            boolQueryBuilder.filter(f -> f.term(t -> t
                    .field("categoryName")
                    .value(categoryName)
            ));
        }

        if (assetTicker != null && !assetTicker.isBlank()) {
            boolQueryBuilder.filter(f -> f.term(t -> t
                    .field("assetTickers")
                    .value(assetTicker)
            ));
        }

        Query finalQuery = Query.of(q -> q.bool(boolQueryBuilder.build()));

        Sort.Direction direction = pageQuery.sortDirection().equalsIgnoreCase("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, pageQuery.sortField())
                .and(Sort.by(direction, "id"));

        PageRequest pageRequest = PageRequest.of(pageQuery.pageNumber() - 1, pageQuery.pageSize(), sort);

        NativeQuery nativeQuery = new NativeQueryBuilder()
                .withQuery(finalQuery)
                .withPageable(pageRequest)
                .withTrackTotalHits(true).build();

        SearchHits<ArticleDocument> searchHits = elasticsearchOperations.search(nativeQuery, ArticleDocument.class);
        SearchPage<ArticleDocument> searchPage = SearchHitSupport.searchPageFor(searchHits, nativeQuery.getPageable());

        List<Article> articles = searchPage.getContent().stream()
                .map(hit -> mapper.toDomain(hit.getContent()))
                .collect(Collectors.toList());

        return new PagedResult<>(
                articles,
                pageQuery.pageNumber(),
                searchPage.getTotalPages(),
                searchPage.getTotalElements(),
                searchPage.hasNext()
        );
    }
}