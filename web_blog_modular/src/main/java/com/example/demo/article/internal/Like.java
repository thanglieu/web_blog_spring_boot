package com.example.demo.article.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "likes")
public class Like {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @ManyToOne
    @JoinColumn(name = "article_id")
    private Article article;

    protected Like() {
    }

    public Like(Long userId, Article article) {
        this.userId = userId;
        this.article = article;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Article getArticle() { return article; }
}
