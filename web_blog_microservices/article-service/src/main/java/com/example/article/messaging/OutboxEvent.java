package com.example.article.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// [MỚI] Không có ở modular (ở đó dùng ApplicationEventPublisher trong bộ nhớ).
/** Một sự kiện chờ gửi sang Kafka. Được ghi cùng giao dịch với thay đổi dữ liệu. */
@Entity
@Table(name = "outbox_events")
public class OutboxEvent {
    @Id
    private String id;

    private String topic;
    private String eventKey;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private LocalDateTime createdAt;
    private LocalDateTime sentAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(String id, String topic, String eventKey, String payload) {
        this.id = id;
        this.topic = topic;
        this.eventKey = eventKey;
        this.payload = payload;
        this.createdAt = LocalDateTime.now();
    }

    public String getTopic() { return topic; }
    public String getEventKey() { return eventKey; }
    public String getPayload() { return payload; }
    public void markSent() { this.sentAt = LocalDateTime.now(); }
}
