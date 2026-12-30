package com.example.article.api;

import com.example.article.domain.ArticleNotFoundException;
import com.example.article.domain.ArticleService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// [MỚI] REST API. Modular: các hàm này nằm trong MainController (trả về view Thymeleaf).
// Người dùng hiện tại lấy từ JWT (@AuthenticationPrincipal), không còn từ HttpSession.
@RestController
class ArticleController {
    private final ArticleService articles;

    ArticleController(ArticleService articles) {
        this.articles = articles;
    }

    @GetMapping("/articles")
    PageDto<ArticleSummary> list(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size) {
        return PageDto.of(articles.findAll(PageRequest.of(page, size)));
    }

    @GetMapping("/articles/search")
    PageDto<ArticleSummary> search(@RequestParam String keyword,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        return PageDto.of(articles.searchByTitle(keyword, PageRequest.of(page, size)));
    }

    @GetMapping("/articles/by-topics")
    List<ArticleSummary> byTopics(@RequestParam List<Long> ids) {
        return articles.findByTopicIds(ids);
    }

    @GetMapping("/articles/by-author/{authorId}")
    List<ArticleSummary> byAuthor(@PathVariable Long authorId) {
        return articles.findByAuthor(authorId);
    }

    @GetMapping("/articles/{id}")
    ArticleDetail detail(@PathVariable Long id) {
        return articles.findDetail(id).orElseThrow(() -> new ArticleNotFoundException(id));
    }

    /** Cần token: người gọi đã thích bài này chưa. */
    @GetMapping("/articles/{id}/liked")
    boolean liked(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return articles.isLikedBy(id, userId(jwt));
    }

    /** Cần token. */
    @PostMapping("/articles")
    ResponseEntity<Map<String, Long>> create(@RequestBody ArticleRequest request, @AuthenticationPrincipal Jwt jwt) {
        Long id = articles.create(userId(jwt), request.title(), request.content(), request.topics());
        return ResponseEntity.status(201).body(Map.of("id", id));
    }

    /** Cần token. */
    @PostMapping("/articles/{id}/comments")
    ResponseEntity<Void> comment(@PathVariable Long id, @RequestBody CommentRequest request,
                                 @AuthenticationPrincipal Jwt jwt) {
        articles.addComment(id, userId(jwt), request.content());
        return ResponseEntity.status(201).build();
    }

    /** Cần token. Trả về trạng thái sau khi bấm. */
    @PostMapping("/articles/{id}/like")
    Map<String, Boolean> like(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return Map.of("liked", articles.toggleLike(id, userId(jwt)));
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
