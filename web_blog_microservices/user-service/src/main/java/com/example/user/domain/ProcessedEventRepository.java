package com.example.user.domain;

import org.springframework.data.jpa.repository.JpaRepository;

// [MỚI] Xem ProcessedEvent.
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {
}
