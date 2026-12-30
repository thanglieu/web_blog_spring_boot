package com.example.web.client;

import com.example.web.dto.TopicRequest;
import com.example.web.dto.TopicSummary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

// [MỚI] Thay cho TopicService của bản modular.
@Component
public class TopicClient extends BackendClient {

    public TopicClient(@Value("${services.topic.url}") String baseUrl) {
        super(baseUrl);
    }

    public List<TopicSummary> list() {
        return client.get().uri("/topics").retrieve()
                .body(new ParameterizedTypeReference<List<TopicSummary>>() { });
    }

    public void create(String token, String name) {
        call(() -> client.post().uri("/admin/topics").headers(bearer(token))
                .body(new TopicRequest(name)).retrieve().toBodilessEntity());
    }

    public void delete(String token, Long id) {
        call(() -> client.delete().uri("/admin/topics/{id}", id).headers(bearer(token))
                .retrieve().toBodilessEntity());
    }
}
