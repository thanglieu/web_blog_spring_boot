package com.example.web.dto;

import java.util.List;

public record ArticleRequest(String title, String content, List<Long> topics) {
}
