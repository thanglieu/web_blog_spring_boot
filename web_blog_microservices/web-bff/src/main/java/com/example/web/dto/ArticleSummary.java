package com.example.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleSummary(Long id, String title, LocalDateTime createdAt, UserSummary author,
                             List<TopicSummary> topics, int likeCount, int commentCount) {
}
