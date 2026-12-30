package com.example.article.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

// [MỚI] Thay cho events.publishEvent(...) của bản modular: sự kiện nằm trong cùng transaction với dữ liệu.
@Component
public class OutboxWriter {
    private final OutboxRepository outbox;
    private final ObjectMapper mapper;

    public OutboxWriter(OutboxRepository outbox, ObjectMapper mapper) {
        this.outbox = outbox;
        this.mapper = mapper;
    }

    /** Gọi bên trong giao dịch của nghiệp vụ để sự kiện và dữ liệu cùng thành công hoặc cùng hủy. */
    @Transactional
    public void write(String topic, String key, Object event) {
        try {
            outbox.save(new OutboxEvent(UUID.randomUUID().toString(), topic, key, mapper.writeValueAsString(event)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Không serialize được sự kiện " + topic, e);
        }
    }
}
