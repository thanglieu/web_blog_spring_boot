package com.example.article.remote;

import com.example.article.api.TopicSummary;

import java.util.Collection;
import java.util.List;

// [MỚI] Thay cho việc inject trực tiếp TopicService.
public interface TopicDirectory {
    /** Trả về danh sách rỗng nếu topic-service không trả lời. */
    List<TopicSummary> findByIds(Collection<Long> ids);
}
