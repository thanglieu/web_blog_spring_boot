package com.example.article.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// [MỚI] Xem OutboxEvent.
public interface OutboxRepository extends JpaRepository<OutboxEvent, String> {
    List<OutboxEvent> findTop50BySentAtIsNullOrderByCreatedAtAsc();
}
