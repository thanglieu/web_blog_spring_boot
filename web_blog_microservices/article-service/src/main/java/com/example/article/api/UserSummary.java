package com.example.article.api;

// [MỚI] Bản sao hợp đồng của user-service. Modular dùng chung record com.example.demo.user.UserSummary.
/** Bản sao hợp đồng của user-service; chỉ giữ trường article-service cần. */
public record UserSummary(Long id, String username, String name) {
}
