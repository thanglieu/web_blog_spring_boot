package com.example.web.client;

import com.example.web.dto.ArticleDetail;
import com.example.web.dto.ArticleRequest;
import com.example.web.dto.ArticleSummary;
import com.example.web.dto.CommentRequest;
import com.example.web.dto.PageDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// [MỚI] Thay cho ArticleService của bản modular.
@Component
public class ArticleClient extends BackendClient {

    public ArticleClient(@Value("${services.article.url}") String baseUrl) {
        super(baseUrl);
    }

    public Page<ArticleSummary> list(int page, int size) {
        PageDto<ArticleSummary> dto = client.get().uri("/articles?page={p}&size={s}", page, size)
                .retrieve().body(new ParameterizedTypeReference<PageDto<ArticleSummary>>() { });
        return dto.toPage();
    }

    public Page<ArticleSummary> search(String keyword, int page, int size) {
        PageDto<ArticleSummary> dto = client.get()
                .uri("/articles/search?keyword={k}&page={p}&size={s}", keyword, page, size)
                .retrieve().body(new ParameterizedTypeReference<PageDto<ArticleSummary>>() { });
        return dto.toPage();
    }

    public List<ArticleSummary> byTopics(List<Long> topicIds) {
        String csv = topicIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        return client.get().uri("/articles/by-topics?ids={ids}", csv).retrieve()
                .body(new ParameterizedTypeReference<List<ArticleSummary>>() { });
    }

    public List<ArticleSummary> byAuthor(Long authorId) {
        return client.get().uri("/articles/by-author/{id}", authorId).retrieve()
                .body(new ParameterizedTypeReference<List<ArticleSummary>>() { });
    }

    public Optional<ArticleDetail> detail(Long id) {
        try {
            return Optional.ofNullable(client.get().uri("/articles/{id}", id).retrieve().body(ArticleDetail.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    public boolean liked(String token, Long id) {
        Boolean liked = call(() -> client.get().uri("/articles/{id}/liked", id).headers(bearer(token))
                .retrieve().body(Boolean.class));
        return Boolean.TRUE.equals(liked);
    }

    public void create(String token, ArticleRequest request) {
        call(() -> client.post().uri("/articles").headers(bearer(token)).body(request)
                .retrieve().toBodilessEntity());
    }

    public void comment(String token, Long id, String content) {
        call(() -> client.post().uri("/articles/{id}/comments", id).headers(bearer(token))
                .body(new CommentRequest(content)).retrieve().toBodilessEntity());
    }

    public void toggleLike(String token, Long id) {
        call(() -> client.post().uri("/articles/{id}/like", id).headers(bearer(token))
                .retrieve().toBodilessEntity());
    }

    // ---------- quản trị (cần token ADMIN) ----------

    public List<ArticleSummary> listAll(String token) {
        return call(() -> client.get().uri("/admin/articles").headers(bearer(token)).retrieve()
                .body(new ParameterizedTypeReference<List<ArticleSummary>>() { }));
    }

    public void delete(String token, Long id) {
        call(() -> client.delete().uri("/admin/articles/{id}", id).headers(bearer(token))
                .retrieve().toBodilessEntity());
    }
}
