package com.example.article.api;

import com.example.article.domain.ArticleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [MỚI] Tách từ AdminController của bản modular (phần bài viết), nay là REST và yêu cầu role ADMIN.
/** Yêu cầu role ADMIN (cấu hình trong SecurityConfig). */
@RestController
class AdminArticleController {
    private final ArticleService articles;

    AdminArticleController(ArticleService articles) {
        this.articles = articles;
    }

    @GetMapping("/admin/articles")
    List<ArticleSummary> all() {
        return articles.findAll();
    }

    @DeleteMapping("/admin/articles/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        articles.delete(id);
        return ResponseEntity.noContent().build();
    }
}
