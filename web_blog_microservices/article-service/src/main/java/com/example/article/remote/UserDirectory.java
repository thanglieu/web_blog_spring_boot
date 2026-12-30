package com.example.article.remote;

import com.example.article.api.UserSummary;

import java.util.Collection;
import java.util.Map;

// [MỚI] Thay cho việc inject trực tiếp UserService. Interface thuộc article-service, user-service không biết nó.
/** Cách article-service hỏi thông tin người dùng từ user-service. */
public interface UserDirectory {
    /** Trả về map rỗng nếu user-service không trả lời; người gọi phải chịu được trường hợp này. */
    Map<Long, UserSummary> findSummaries(Collection<Long> ids);
}
