package com.example.user.messaging;

// [ĐỔI] Modular: record UserDeleted trong package user, phát bằng ApplicationEventPublisher. Nay là message Kafka (JSON).
/** Sự kiện phát ra khi xóa người dùng (topic user-deleted). */
public record UserDeleted(Long userId) {
}
