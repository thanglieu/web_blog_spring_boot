package com.example.article.messaging;

// [MỚI] Hợp đồng sự kiện giữa article-service và user-service (modular không có: gọi adjustMark trực tiếp).
/** Sự kiện phát ra khi bài viết được thích (+1) hoặc bỏ thích (-1); topic article-liked. */
public record ArticleLiked(String eventId, Long articleId, Long authorId, int delta) {
}
