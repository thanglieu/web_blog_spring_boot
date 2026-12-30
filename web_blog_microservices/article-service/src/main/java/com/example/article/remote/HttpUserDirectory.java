package com.example.article.remote;

import com.example.article.api.UserSummary;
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
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

// [MỚI] Gọi mạng thay cho lời gọi hàm users.findSummaries(...): có timeout, bắt lỗi và trả map rỗng.
@Component
class HttpUserDirectory implements UserDirectory {
    private static final Logger log = LoggerFactory.getLogger(HttpUserDirectory.class);

    private final RestClient client;
    private final String internalKey;

    HttpUserDirectory(@Value("${services.user.url}") String baseUrl,
                      @Value("${app.internal-key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(500);
        factory.setReadTimeout(1500);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.internalKey = internalKey;
    }

    @Override
    public Map<Long, UserSummary> findSummaries(Collection<Long> ids) {
        List<Long> wanted = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (wanted.isEmpty()) {
            return Map.of();
        }
        String csv = wanted.stream().map(String::valueOf).collect(Collectors.joining(","));
        try {
            List<UserSummary> body = client.get()
                    .uri("/internal/users/summaries?ids={ids}", csv)
                    .header("X-Internal-Key", internalKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<UserSummary>>() { });
            return body == null ? Map.of()
                    : body.stream().collect(Collectors.toMap(UserSummary::id, u -> u));
        } catch (RestClientException e) {
            log.warn("Không gọi được user-service: {}", e.toString());
            return Map.of();
        }
    }
}
