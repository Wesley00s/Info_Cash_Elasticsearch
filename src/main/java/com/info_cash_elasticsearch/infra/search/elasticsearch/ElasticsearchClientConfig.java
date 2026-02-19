package com.info_cash_elasticsearch.infra.search.elasticsearch;

import lombok.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.support.HttpHeaders;

import java.time.Duration;

@Configuration
public class ElasticsearchClientConfig extends ElasticsearchConfiguration {

    @Override
    @NonNull
    public ClientConfiguration clientConfiguration() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/vnd.elasticsearch+json;compatible-with=9");
        headers.set("Content-Type", "application/vnd.elasticsearch+json;compatible-with=9");

        return ClientConfiguration.builder()
                .connectedTo("elasticsearch:9200")
                .withConnectTimeout(Duration.ofSeconds(10))
                .withSocketTimeout(Duration.ofSeconds(30))
                .withDefaultHeaders(headers)
                .build();
    }
}