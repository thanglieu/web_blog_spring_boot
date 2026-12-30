package com.example.article.api;

// [MỚI] Thân request JSON cho POST /articles/{id}/comments. Modular nhận @RequestParam content.
public record CommentRequest(String content) {
}
