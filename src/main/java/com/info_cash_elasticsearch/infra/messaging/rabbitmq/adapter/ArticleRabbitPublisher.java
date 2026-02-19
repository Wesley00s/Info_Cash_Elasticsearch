package com.info_cash_elasticsearch.infra.messaging.rabbitmq.adapter;

import com.info_cash_elasticsearch.domain.model.Article;
import com.info_cash_elasticsearch.domain.port.out.ArticleMessagingPort;
import com.info_cash_elasticsearch.infra.messaging.rabbitmq.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleRabbitPublisher implements ArticleMessagingPort {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishArticleCreated(Article article) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_SYNC,
                article
        );
    }

    @Override
    public void publishArticlesBatch(List<Article> articles) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_SYNC_ELASTIC, articles);
    }
}