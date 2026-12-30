package com.example.web.dto;

import java.time.LocalDateTime;

public record CommentView(Long id, String content, LocalDateTime createdAt, UserSummary author) {
}
