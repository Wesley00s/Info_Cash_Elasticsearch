package com.info_cash_elasticsearch.domain.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
    private Long id;
    private String title;
    private String content;
    private Instant publishedAt;
    private Author author;
    private Category category;
    private Set<Asset> assets;
}
