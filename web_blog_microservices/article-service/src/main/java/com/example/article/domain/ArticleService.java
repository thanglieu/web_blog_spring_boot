package com.example.article.domain;

import com.example.article.api.ArticleDetail;
import com.example.article.api.ArticleSummary;
import com.example.article.api.CommentView;
import com.example.article.api.TopicSummary;
import com.example.article.api.UserSummary;
import com.example.article.messaging.ArticleLiked;
import com.example.article.messaging.OutboxWriter;
import com.example.article.remote.TopicDirectory;
import com.example.article.remote.UserDirectory;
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
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ bài viết. Tên tác giả và chủ đề lấy qua UserDirectory và TopicDirectory (gọi mạng);
 * điểm của tác giả được cập nhật gián tiếp qua sự kiện article-liked.
 *
 * [ĐỔI so với modular]
 *  - Modular: inject UserService và TopicService (bean cùng tiến trình, gọi hàm).
 *    Nay: inject UserDirectory và TopicDirectory (gọi HTTP, có thể lỗi hoặc trả rỗng).
 *  - Modular: toggleLike gọi users.adjustMark(...) trong cùng transaction.
 *    Nay: toggleLike ghi sự kiện article-liked vào outbox; user-service cộng điểm sau.
 *  - Modular: thiếu bài viết ném IllegalArgumentException. Nay: ArticleNotFoundException (HTTP 404).
 * [GIỮ] Luật nghiệp vụ, entity, repository, cách gom id để tra một lần cho cả danh sách.
 */
@Service
@Transactional
public class ArticleService {
    /**
     * [ĐỔI] Modular: DELETED_USER ("Người dùng đã xóa"), vì khi đó chỉ có thể là user đã bị xóa.
     * Nay còn dùng khi user-service không trả lời, nên đổi tên và nhãn cho đúng nghĩa.
     */
    private static final UserSummary UNKNOWN_USER = new UserSummary(null, "?", "(không rõ)");

    private final ArticleRepository articles;
    private final CommentRepository comments;
    private final LikeRepository likes;
    // [ĐỔI] Modular: private final UserService users;  private final TopicService topics;
    private final UserDirectory users;
    private final TopicDirectory topics;
    // [MỚI] Ghi sự kiện vào bảng outbox cùng transaction với dữ liệu
    private final OutboxWriter outbox;

    public ArticleService(ArticleRepository articles, CommentRepository comments, LikeRepository likes,
                          UserDirectory users, TopicDirectory topics, OutboxWriter outbox) {
        this.articles = articles;
        this.comments = comments;
        this.likes = likes;
        this.users = users;
        this.topics = topics;
        this.outbox = outbox;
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
            // [ĐỔI] Modular: users.findSummaries là lời gọi hàm. Nay là HTTP (xem HttpUserDirectory).
            Map<Long, UserSummary> authors = users.findSummaries(authorIds(a));
            List<CommentView> views = comments.findByArticleOrderByCreatedAtDesc(a).stream()
                    .map(c -> new CommentView(c.getId(), c.getContent(), c.getCreatedAt(),
                            authors.getOrDefault(c.getAuthorId(), UNKNOWN_USER)))
                    .toList();
            return new ArticleDetail(a.getId(), a.getTitle(), a.getContent(), a.getCreatedAt(),
                    authors.getOrDefault(a.getAuthorId(), UNKNOWN_USER),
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

    /**
     * Thích hoặc bỏ thích. Lượt thích và sự kiện article-liked được ghi cùng một giao dịch (outbox);
     * user-service sẽ cộng hoặc trừ điểm tác giả sau đó. Trả về true nếu giờ là đã thích.
     *
     * [ĐỔI] Modular:
     *     likes.save(new Like(userId, article));
     *     users.adjustMark(article.getAuthorId(), +1);   // cùng một transaction, điểm đổi ngay
     * Nay hai bảng thuộc hai cơ sở dữ liệu nên không còn transaction chung:
     * chỉ lưu like và ghi sự kiện; điểm đổi sau vài giây khi user-service nhận sự kiện.
     */
    public boolean toggleLike(Long articleId, Long userId) {
        Article article = require(articleId);
        Like existing = likes.findByUserIdAndArticleId(userId, articleId);
        if (existing != null) {
            likes.delete(existing);
            publishLiked(article, -1);
            return false;
        }
        likes.save(new Like(userId, article));
        publishLiked(article, +1);
        return true;
    }

    public void delete(Long id) {
        articles.deleteById(id);
    }

    // ---------- nội bộ ----------

    /** [MỚI] Thay cho lời gọi users.adjustMark(...) của bản modular. */
    private void publishLiked(Article article, int delta) {
        outbox.write("article-liked", String.valueOf(article.getAuthorId()),
                new ArticleLiked(UUID.randomUUID().toString(), article.getId(), article.getAuthorId(), delta));
    }

    private Article require(Long id) {
        // [ĐỔI] Modular: orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bài viết với id: " + id))
        return articles.findById(id).orElseThrow(() -> new ArticleNotFoundException(id));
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

    /** Gom id tác giả và chủ đề rồi hỏi mỗi service đúng một lần cho cả danh sách. */
    private List<ArticleSummary> summarize(List<Article> list) {
        Set<Long> authorIds = list.stream().map(Article::getAuthorId).filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> topicIds = list.stream().flatMap(a -> a.getTopicIds().stream()).collect(Collectors.toSet());
        // [ĐỔI] Modular: lời gọi hàm, luôn có kết quả. Nay là HTTP: có thể chậm, có thể trả map rỗng
        // khi user-service lỗi, nên mỗi getOrDefault bên dưới đều có giá trị dự phòng UNKNOWN_USER.
        Map<Long, UserSummary> authors = users.findSummaries(authorIds);
        Map<Long, TopicSummary> topicById = topics.findByIds(topicIds).stream()
                .collect(Collectors.toMap(TopicSummary::id, t -> t));
        return list.stream().map(a -> new ArticleSummary(
                a.getId(), a.getTitle(), a.getCreatedAt(),
                authors.getOrDefault(a.getAuthorId(), UNKNOWN_USER),
                a.getTopicIds().stream().map(topicById::get).filter(Objects::nonNull).toList(),
                a.getLikes().size(), a.getComments().size())).toList();
    }
}
