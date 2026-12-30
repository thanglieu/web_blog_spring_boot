package com.example.demo.article;

import com.example.demo.user.UserSummary;

import java.time.LocalDateTime;

public record CommentView(Long id, String content, LocalDateTime createdAt, UserSummary author) {
}
