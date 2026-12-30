package com.example.demo.article;

import com.example.demo.article.internal.Article;
import com.example.demo.article.internal.ArticleRepository;
import com.example.demo.article.internal.Comment;
import com.example.demo.article.internal.CommentRepository;
import com.example.demo.article.internal.Like;
import com.example.demo.article.internal.LikeRepository;
import com.example.demo.topic.TopicService;
import com.example.demo.topic.TopicSummary;
import com.example.demo.user.UserService;
import com.example.demo.user.UserSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Cửa vào duy nhất của module article. Tên tác giả và tên chủ đề lấy qua
 * UserService và TopicService, không đọc bảng của hai module đó.
 */
@Service
@Transactional
public class ArticleService {
    private static final UserSummary DELETED_USER = new UserSummary(null, "?", "Người dùng đã xóa");

    private final ArticleRepository articles;
    private final CommentRepository comments;
    private final LikeRepository likes;
    private final UserService users;
    private final TopicService topics;

    public ArticleService(ArticleRepository articles, CommentRepository comments, LikeRepository likes,
                          UserService users, TopicService topics) {
        this.articles = articles;
        this.comments = comments;
        this.likes = likes;
        this.users = users;
        this.topics = topics;
    }

    // ---------- đọc ----------

    @Transactional(readOnly = true)
    public Page<ArticleSummary> findAll(Pageable pageable) {
        return summarize(articles.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public List<ArticleSummary> findAll() {
        return summarize(articles.findAll());
    }

    @Transactional(readOnly = true)
    public Page<ArticleSummary> searchByTitle(String keyword, Pageable pageable) {
        return summarize(articles.findByTitleContainingIgnoreCase(keyword, pageable));
    }

    @Transactional(readOnly = true)
    public List<ArticleSummary> findByTopicIds(List<Long> topicIds) {
        return summarize(articles.findDistinctByTopicIds(topicIds));
    }

    @Transactional(readOnly = true)
    public List<ArticleSummary> findByAuthor(Long authorId) {
        return summarize(articles.findByAuthorId(authorId));
    }

    @Transactional(readOnly = true)
    public Optional<ArticleDetail> findDetail(Long id) {
        return articles.findById(id).map(a -> {
            Map<Long, UserSummary> authors = users.findSummaries(authorIds(a));
            List<CommentView> views = comments.findByArticleOrderByCreatedAtDesc(a).stream()
                    .map(c -> new CommentView(c.getId(), c.getContent(), c.getCreatedAt(),
                            authors.getOrDefault(c.getAuthorId(), DELETED_USER)))
                    .toList();
            return new ArticleDetail(a.getId(), a.getTitle(), a.getContent(), a.getCreatedAt(),
                    authors.getOrDefault(a.getAuthorId(), DELETED_USER),
                    topics.findByIds(a.getTopicIds()), a.getLikes().size(), views);
        });
    }

    @Transactional(readOnly = true)
    public boolean isLikedBy(Long articleId, Long userId) {
        return likes.existsByUserIdAndArticleId(userId, articleId);
    }

    // ---------- ghi ----------

    public Long create(Long authorId, String title, String content, Collection<Long> topicIds) {
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setAuthorId(authorId);
        article.setCreatedAt(LocalDateTime.now());
        if (topicIds != null) {
            article.setTopicIds(new LinkedHashSet<>(topicIds));
        }
        return articles.save(article).getId();
    }

    public void addComment(Long articleId, Long authorId, String content) {
        Article article = require(articleId);
        comments.save(new Comment(content, LocalDateTime.now(), authorId, article));
    }

    /** Thích hoặc bỏ thích; điểm của tác giả bài viết tăng hoặc giảm 1. Trả về true nếu giờ là đã thích. */
    public boolean toggleLike(Long articleId, Long userId) {
        Article article = require(articleId);
        Like existing = likes.findByUserIdAndArticleId(userId, articleId);
        if (existing != null) {
            likes.delete(existing);
            users.adjustMark(article.getAuthorId(), -1);
            return false;
        }
        likes.save(new Like(userId, article));
        users.adjustMark(article.getAuthorId(), +1);
        return true;
    }

    public void delete(Long id) {
        articles.deleteById(id);
    }

    // ---------- nội bộ ----------

    private Article require(Long id) {
        return articles.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bài viết với id: " + id));
    }

    private static Set<Long> authorIds(Article a) {
        Set<Long> ids = new HashSet<>();
        ids.add(a.getAuthorId());
        a.getComments().forEach(c -> ids.add(c.getAuthorId()));
        return ids;
    }

    private Page<ArticleSummary> summarize(Page<Article> page) {
        return new PageImpl<>(summarize(page.getContent()), page.getPageable(), page.getTotalElements());
    }

    /** Gom id tác giả và chủ đề rồi tra mỗi loại một lần cho cả danh sách. */
    private List<ArticleSummary> summarize(List<Article> list) {
        Set<Long> authorIds = list.stream().map(Article::getAuthorId).collect(Collectors.toSet());
        Set<Long> topicIds = list.stream().flatMap(a -> a.getTopicIds().stream()).collect(Collectors.toSet());
        Map<Long, UserSummary> authors = users.findSummaries(authorIds);
        Map<Long, TopicSummary> topicById = topics.findByIds(topicIds).stream()
                .collect(Collectors.toMap(TopicSummary::id, t -> t));
        return list.stream().map(a -> new ArticleSummary(
                a.getId(), a.getTitle(), a.getCreatedAt(),
                authors.getOrDefault(a.getAuthorId(), DELETED_USER),
                a.getTopicIds().stream().map(topicById::get).filter(java.util.Objects::nonNull).toList(),
                a.getLikes().size(), a.getComments().size())).toList();
    }
}
