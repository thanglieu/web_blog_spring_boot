package com.example.article.remote;

import com.example.article.api.TopicSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

// [MỚI] Gọi mạng thay cho topics.findByIds(...).
@Component
class HttpTopicDirectory implements TopicDirectory {
    private static final Logger log = LoggerFactory.getLogger(HttpTopicDirectory.class);

    private final RestClient client;
    private final String internalKey;

    HttpTopicDirectory(@Value("${services.topic.url}") String baseUrl,
                       @Value("${app.internal-key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(500);
        factory.setReadTimeout(1500);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.internalKey = internalKey;
    }

    @Override
    public List<TopicSummary> findByIds(Collection<Long> ids) {
        List<Long> wanted = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (wanted.isEmpty()) {
            return List.of();
        }
        String csv = wanted.stream().map(String::valueOf).collect(Collectors.joining(","));
        try {
            List<TopicSummary> body = client.get()
                    .uri("/internal/topics?ids={ids}", csv)
                    .header("X-Internal-Key", internalKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<TopicSummary>>() { });
            return body == null ? List.of() : body;
        } catch (RestClientException e) {
            log.warn("Không gọi được topic-service: {}", e.toString());
            return List.of();
        }
    }
}
