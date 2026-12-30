package com.example.demo.article.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByAuthorId(Long authorId);

    Page<Article> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    @Query("select distinct a from Article a join a.topicIds t where t in :topicIds")
    List<Article> findDistinctByTopicIds(@Param("topicIds") List<Long> topicIds);
}
