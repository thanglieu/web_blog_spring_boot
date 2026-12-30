package com.example.topic.domain;

import com.example.topic.api.TopicSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

// [GIỮ] Nội dung như TopicService của module topic ở bản modular, chỉ đổi package.
@Service
@Transactional
public class TopicService {
    private final TopicRepository topics;

    public TopicService(TopicRepository topics) {
        this.topics = topics;
    }

    @Transactional(readOnly = true)
    public List<TopicSummary> findAll() {
        return topics.findAll().stream().map(TopicService::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<TopicSummary> findByIds(Collection<Long> ids) {
        return topics.findAllById(ids).stream().map(TopicService::toSummary).toList();
    }

    public TopicSummary create(String name) {
        return toSummary(topics.save(new Topic(name)));
    }

    public void deleteById(Long id) {
        topics.deleteById(id);
    }

    private static TopicSummary toSummary(Topic t) {
        return new TopicSummary(t.getId(), t.getName());
    }
}
