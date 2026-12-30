package com.example.article.api;

import java.time.LocalDateTime;
import java.util.List;

// [GIỮ] Cùng cấu trúc như modular, chỉ đổi package.
public record ArticleSummary(Long id, String title, LocalDateTime createdAt, UserSummary author,
                             List<TopicSummary> topics, int likeCount, int commentCount) {
}
