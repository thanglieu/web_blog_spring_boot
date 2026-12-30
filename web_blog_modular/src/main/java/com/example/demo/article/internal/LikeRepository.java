package com.example.demo.article.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LikeRepository extends JpaRepository<Like, Long> {
    boolean existsByUserIdAndArticleId(Long userId, Long articleId);

    Like findByUserIdAndArticleId(Long userId, Long articleId);

    List<Like> findByUserId(Long userId);
}
