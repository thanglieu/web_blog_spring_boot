package com.example.user.messaging;

import com.example.user.domain.ProcessedEvent;
import com.example.user.domain.ProcessedEventRepository;
import com.example.user.domain.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// [MỚI] Thay cho lời gọi users.adjustMark(...) trong ArticleService.toggleLike của bản modular.
// Có kiểm tra eventId đã xử lý vì Kafka (và outbox) có thể giao cùng một message nhiều lần.
/** Cộng hoặc trừ điểm tác giả khi bài viết được thích hoặc bỏ thích. */
@Component
class ArticleLikedConsumer {
    private final UserService users;
    private final ProcessedEventRepository processed;
    private final ObjectMapper mapper;

    ArticleLikedConsumer(UserService users, ProcessedEventRepository processed, ObjectMapper mapper) {
        this.users = users;
        this.processed = processed;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "article-liked")
    @Transactional
    public void on(String payload) throws JsonProcessingException {
        ArticleLiked event = mapper.readValue(payload, ArticleLiked.class);
        if (processed.existsById(event.eventId())) {
            return;   // đã xử lý rồi, bỏ qua bản gửi trùng
        }
        users.adjustMark(event.authorId(), event.delta());
        processed.save(new ProcessedEvent(event.eventId()));
    }
}
