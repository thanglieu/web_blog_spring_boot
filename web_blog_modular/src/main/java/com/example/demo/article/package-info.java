/** Bài viết, bình luận, lượt thích. Dùng user và topic qua UserService và TopicService. */
@ApplicationModule(allowedDependencies = {"user", "topic"})
package com.example.demo.article;

import org.springframework.modulith.ApplicationModule;
