package com.example.demo.topic;

import com.example.demo.topic.internal.Topic;
import com.example.demo.topic.internal.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/** Cửa vào duy nhất của module topic. */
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
