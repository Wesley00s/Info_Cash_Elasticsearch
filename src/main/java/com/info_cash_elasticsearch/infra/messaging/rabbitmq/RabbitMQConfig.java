package com.info_cash_elasticsearch.infra.messaging.rabbitmq;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "article.exchange";
    public static final String QUEUE_SYNC_ELASTIC = "article.sync.elastic.queue";
    public static final String ROUTING_KEY_SYNC = "article.routing.sync";

    @Bean
    public Queue syncElasticQueue() {
        return new Queue(QUEUE_SYNC_ELASTIC, true);
    }

    @Bean
    public DirectExchange articleExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding bindingSyncElastic(Queue syncElasticQueue, DirectExchange articleExchange) {
        return BindingBuilder.bind(syncElasticQueue).to(articleExchange).with(ROUTING_KEY_SYNC);
    }

    @Bean
    @SuppressWarnings("removal")
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}