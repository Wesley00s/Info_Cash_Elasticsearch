package com.info_cash_elasticsearch.presentation.controller;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.pagination.PageQuery;
import com.info_cash_elasticsearch.domain.pagination.PagedResult;
import com.info_cash_elasticsearch.domain.port.in.CreateArticleUseCase;
import com.info_cash_elasticsearch.domain.port.in.SearchPostgresArticleUseCase;
import com.info_cash_elasticsearch.domain.port.in.SearchElasticArticleUseCase;
import com.info_cash_elasticsearch.presentation.controller.request.CreateArticleRequest;
import com.info_cash_elasticsearch.presentation.controller.response.ApiResponse;
import com.info_cash_elasticsearch.presentation.controller.response.ArticleResponse;
import com.info_cash_elasticsearch.presentation.controller.response.PaginationResponse;
import com.info_cash_elasticsearch.presentation.mapper.ArticleWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final CreateArticleUseCase createArticleUseCase;
    private final SearchPostgresArticleUseCase searchPostgresArticleUseCase;
    private final SearchElasticArticleUseCase searchElasticArticleUseCase;
    private final ArticleWebMapper mapper;

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody CreateArticleRequest request) {
        Article articleToCreate = mapper.toDomain(request);
        Article savedArticle = createArticleUseCase.execute(articleToCreate);
        ArticleResponse response = mapper.toResponse(savedArticle);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/postgres/search")
    public ResponseEntity<ApiResponse<ArticleResponse>> searchPostgresHeavy(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam String categoryName,
            @RequestParam String assetTicker,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishedAt") String sort,
            @RequestParam(defaultValue = "DESC") String dir
    ) {
        PageQuery pageQuery = new PageQuery(page, size, sort, dir);
        PagedResult<Article> result = searchPostgresArticleUseCase.execute(keyword, categoryName, assetTicker, pageQuery);
        List<ArticleResponse> articleResponses = result.data().stream()
                .map(mapper::toResponse)
                .toList();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        articleResponses,
                        new PaginationResponse(
                                result.currentPage(),
                                size, result.totalElements(),
                                result.totalPages()
                        )
                )
        );
    }

    @GetMapping("/elastic/search")
    public ResponseEntity<ApiResponse<ArticleResponse>> searchElasticFast(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam String categoryName,
            @RequestParam String assetTicker,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishedAt") String sort,
            @RequestParam(defaultValue = "DESC") String dir
    ) {
        PageQuery pageQuery = new PageQuery(page, size, sort, dir);
        PagedResult<Article> result = searchElasticArticleUseCase.executeFast(keyword, categoryName, assetTicker, pageQuery);

        List<ArticleResponse> articleResponses = result.data().stream()
                .map(mapper::toResponse)
                .toList();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        articleResponses,
                        new PaginationResponse(
                                result.currentPage(),
                                size,
                                result.totalElements(),
                                result.totalPages()
                        )
                )
        );
    }
}