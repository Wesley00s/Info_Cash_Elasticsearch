package com.info_cash_elasticsearch.infra.persistence.postgres.seeder;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.model.Asset;
import com.info_cash_elasticsearch.domain.model.Author;
import com.info_cash_elasticsearch.domain.model.Category;
import com.info_cash_elasticsearch.domain.port.out.ArticleMessagingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seeder.enabled", havingValue = "true")
public class DatabaseSeeder implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final ArticleMessagingPort messagingPort;

    private final Faker faker = new Faker();

    @Override
    public void run(String @NonNull ... args) {
        int totalToGenerate = 10_000_000;
        int batchSize = 100_000;
        log.info("STARTING TURBO MODE: Generating {} articles with JDBC Batch...", totalToGenerate);

        Long maxId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) FROM articles", Long.class);
        AtomicLong idGenerator = new AtomicLong(maxId + 1);

        Author defaultAuthor = new Author();
        defaultAuthor.setId(1L);
        defaultAuthor.setName("System Administrator");
        Category defaultCategory = new Category();
        defaultCategory.setId(1L);
        defaultCategory.setName("Stocks");
        Asset defaultAsset = new Asset();
        defaultAsset.setId(1L);
        defaultAsset.setTicker("VALE3");
        List<Article> batch = new ArrayList<>(batchSize);
        long startTime = System.currentTimeMillis();

        String baseSqlArticle = "INSERT INTO articles (id, title, content, published_at, author_id, category_id) VALUES (?, ?, ?, ?, ?, ?)";
        String baseSqlJoin = "INSERT INTO article_assets (article_id, asset_id) VALUES (?, ?)";

        for (int i = 1; i <= totalToGenerate; i++) {
            Article article = new Article();
            article.setId(idGenerator.getAndIncrement());
            article.setTitle(faker.book().title());
            article.setContent(faker.lorem().sentence(20) + " dividendos " + faker.lorem().sentence(10));
            article.setPublishedAt(Instant.now());
            article.setAuthor(defaultAuthor);
            article.setCategory(defaultCategory);
            article.setAssets(Set.of(defaultAsset));

            batch.add(article);

            if (batch.size() >= batchSize || i == totalToGenerate) {
                saveBatch(batch, baseSqlArticle, baseSqlJoin);
                batch.clear();

                if (i % 50_000 == 0) {
                    log.info("Progress: {} / {} processed...", i, totalToGenerate);
                }
            }
        }

        jdbcTemplate.execute("SELECT setval('articles_id_seq', " + idGenerator.get() + ")");

        long endTime = System.currentTimeMillis();
        log.info("MISSION ACCOMPLISHED! Total time: {} seconds.", (endTime - startTime) / 1000);
    }

    private void saveBatch(List<Article> batch, String sqlArticle, String sqlJoin) {
        jdbcTemplate.batchUpdate(sqlArticle, batch, batch.size(), (ps, article) -> {
            ps.setLong(1, article.getId());
            ps.setString(2, article.getTitle());
            ps.setString(3, article.getContent());
            ps.setTimestamp(4, Timestamp.from(article.getPublishedAt()));
            ps.setLong(5, article.getAuthor().getId());
            ps.setLong(6, article.getCategory().getId());
        });

        jdbcTemplate.batchUpdate(sqlJoin, batch, batch.size(), (ps, article) -> {
            ps.setLong(1, article.getId());
            ps.setLong(2, 1L);
        });

        messagingPort.publishArticlesBatch(batch);
    }
}