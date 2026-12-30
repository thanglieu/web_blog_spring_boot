package com.example.article.api;

import java.time.LocalDateTime;
import java.util.List;

// [GIỮ] Cùng cấu trúc như modular, chỉ đổi package.
public record ArticleDetail(Long id, String title, String content, LocalDateTime createdAt,
                            UserSummary author, List<TopicSummary> topics, int likeCount,
                            List<CommentView> comments) {
}
