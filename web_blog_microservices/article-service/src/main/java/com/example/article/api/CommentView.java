package com.example.article.api;

import java.time.LocalDateTime;

// [GIỮ] Cùng cấu trúc như modular, chỉ đổi package.
public record CommentView(Long id, String content, LocalDateTime createdAt, UserSummary author) {
}
