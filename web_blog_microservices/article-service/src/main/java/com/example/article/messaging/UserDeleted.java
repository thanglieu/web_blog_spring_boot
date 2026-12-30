package com.example.article.messaging;

// [MỚI] Bản sao hợp đồng sự kiện của user-service. Modular: record UserDeleted trong package user.
/** Sự kiện nhận từ user-service (topic user-deleted). */
public record UserDeleted(Long userId) {
}
