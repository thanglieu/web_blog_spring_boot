package com.example.user.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// [MỚI] Chống cộng điểm hai lần khi Kafka giao trùng message. Modular không cần vì không có message.
/** Ghi lại sự kiện đã xử lý để nhận trùng cũng không cộng điểm hai lần. */
@Entity
@Table(name = "processed_events")
public class ProcessedEvent {
    @Id
    private String id;

    protected ProcessedEvent() {
    }

    public ProcessedEvent(String id) {
        this.id = id;
    }

    public String getId() { return id; }
}
