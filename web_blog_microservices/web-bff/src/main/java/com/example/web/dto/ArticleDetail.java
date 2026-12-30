package com.example.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleDetail(Long id, String title, String content, LocalDateTime createdAt,
                            UserSummary author, List<TopicSummary> topics, int likeCount,
                            List<CommentView> comments) {
}
