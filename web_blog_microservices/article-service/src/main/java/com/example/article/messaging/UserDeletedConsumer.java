package com.example.article.messaging;

import com.example.article.domain.ArticleRepository;
import com.example.article.domain.CommentRepository;
import com.example.article.domain.LikeRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// [ĐỔI] Modular: UserDeletedListener, @EventListener chạy đồng bộ trong transaction của UserService.delete.
// Nay: @KafkaListener nhận message, chạy sau một khoảng trễ và có thể nhận lại nhiều lần.
// [GIỮ] Thân hàm (xóa bài viết rồi bình luận rồi lượt thích) giữ nguyên.
/** Dọn bài viết, bình luận, lượt thích của người dùng đã bị xóa. Chạy lại nhiều lần vẫn an toàn. */
@Component
class UserDeletedConsumer {
    private final ArticleRepository articles;
    private final CommentRepository comments;
    private final LikeRepository likes;
    private final ObjectMapper mapper;

    UserDeletedConsumer(ArticleRepository articles, CommentRepository comments,
                        LikeRepository likes, ObjectMapper mapper) {
        this.articles = articles;
        this.comments = comments;
        this.likes = likes;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "user-deleted")
    @Transactional
    public void on(String payload) throws JsonProcessingException {
        UserDeleted event = mapper.readValue(payload, UserDeleted.class);
        // Xóa bài viết trước (kéo theo bình luận, lượt thích của bài đó), rồi tới phần còn lại.
        articles.deleteAll(articles.findByAuthorId(event.userId()));
        comments.deleteAll(comments.findByAuthorId(event.userId()));
        likes.deleteAll(likes.findByUserId(event.userId()));
    }
}
