package com.example.demo.article.internal;

import com.example.demo.user.UserDeleted;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Khi một người dùng bị xóa, dọn bài viết, bình luận và lượt thích của họ. */
@Component
class UserDeletedListener {
    private final ArticleRepository articles;
    private final CommentRepository comments;
    private final LikeRepository likes;

    UserDeletedListener(ArticleRepository articles, CommentRepository comments, LikeRepository likes) {
        this.articles = articles;
        this.comments = comments;
        this.likes = likes;
    }

    @EventListener
    @Transactional
    void on(UserDeleted event) {
        // Xóa bài viết trước (kéo theo bình luận, lượt thích của bài đó), rồi tới phần còn lại.
        articles.deleteAll(articles.findByAuthorId(event.userId()));
        comments.deleteAll(comments.findByAuthorId(event.userId()));
        likes.deleteAll(likes.findByUserId(event.userId()));
    }
}
