package com.example.user.messaging;

// [MỚI] Modular không có sự kiện này: ArticleService gọi thẳng users.adjustMark(...).
/** Sự kiện nhận từ article-service (topic article-liked); delta là +1 hoặc -1. */
public record ArticleLiked(String eventId, Long articleId, Long authorId, int delta) {
}
