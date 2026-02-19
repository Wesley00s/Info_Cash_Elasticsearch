package com.info_cash_elasticsearch.infra.messaging.rabbitmq.adapter;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.infra.search.elasticsearch.document.ArticleDocument;
import com.info_cash_elasticsearch.infra.search.elasticsearch.mapper.ArticleElasticMapper;
import com.info_cash_elasticsearch.infra.search.elasticsearch.repository.ElasticArticleRepo;
import com.info_cash_elasticsearch.infra.messaging.rabbitmq.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleRabbitListener {

    private final ElasticArticleRepo elasticRepo;
    private final ArticleElasticMapper elasticMapper;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_SYNC_ELASTIC)
    public void consumeBatch(List<Article> articles) {
        List<ArticleDocument> docs = articles.stream().map(elasticMapper::toDocument).toList();
        elasticRepo.saveAll(docs);
    }
}