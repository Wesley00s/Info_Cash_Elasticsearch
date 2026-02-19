package com.info_cash_elasticsearch.infra.search.elasticsearch.mapper;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.model.Asset;
import com.info_cash_elasticsearch.domain.model.Author;
import com.info_cash_elasticsearch.domain.model.Category;
import com.info_cash_elasticsearch.infra.search.elasticsearch.document.ArticleDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ArticleElasticMapper {

    @Mapping(source = "author.name", target = "authorName")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(target = "assetTickers", expression = "java(article.getAssets().stream().map(com.info_cash_elasticsearch.domain.model.Asset::getTicker).toList())")
    ArticleDocument toDocument(Article article);

    @Mapping(target = "author", source = "authorName", qualifiedByName = "mapAuthorFromName")
    @Mapping(target = "category", source = "categoryName", qualifiedByName = "mapCategoryFromName")
    @Mapping(target = "assets", source = "assetTickers", qualifiedByName = "mapAssetsFromTickers")
    Article toDomain(ArticleDocument document);

    @Named("mapAuthorFromName")
    default Author mapAuthor(String name) {
        if (name == null) return null;
        Author author = new Author();
        author.setName(name);
        return author;
    }

    @Named("mapCategoryFromName")
    default Category mapCategory(String name) {
        if (name == null) return null;
        Category category = new Category();
        category.setName(name);
        return category;
    }

    @Named("mapAssetsFromTickers")
    default Set<Asset> mapAssets(List<String> tickers) {
        if (tickers == null || tickers.isEmpty()) return Collections.emptySet();
        return tickers.stream().map(ticker -> {
            Asset asset = new Asset();
            asset.setTicker(ticker);
            return asset;
        }).collect(Collectors.toSet());
    }
}