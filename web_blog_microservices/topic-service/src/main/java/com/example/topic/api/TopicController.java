package com.example.topic.api;

import com.example.topic.domain.TopicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [MỚI] REST. Gom phần chủ đề của MainController và AdminController modular.
// Modular: article gọi TopicService.findByIds trực tiếp; nay gọi qua /internal/topics.
@RestController
class TopicController {
    private final TopicService topics;

    TopicController(TopicService topics) {
        this.topics = topics;
    }

    @GetMapping("/topics")
    List<TopicSummary> list() {
        return topics.findAll();
    }

    /** Yêu cầu role ADMIN. */
    @PostMapping("/admin/topics")
    ResponseEntity<TopicSummary> create(@RequestBody TopicRequest request) {
        return ResponseEntity.status(201).body(topics.create(request.name()));
    }

    /** Yêu cầu role ADMIN. */
    @DeleteMapping("/admin/topics/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        topics.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Dành cho service khác, được bảo vệ bằng InternalKeyFilter. */
    @GetMapping("/internal/topics")
    List<TopicSummary> byIds(@RequestParam List<Long> ids) {
        return topics.findByIds(ids);
    }
}
