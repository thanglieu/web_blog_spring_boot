package com.example.article.api;

import java.util.List;

// [MỚI] Thân request JSON cho POST /articles. Modular dùng ArticleForm trong controller.
public record ArticleRequest(String title, String content, List<Long> topics) {
}
