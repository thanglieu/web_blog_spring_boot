package com.example.article.domain;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// [MỚI] Modular ném IllegalArgumentException. Nay là lỗi có mã HTTP 404 để client (web-bff) phân biệt được.
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ArticleNotFoundException extends RuntimeException {
    public ArticleNotFoundException(Long id) {
        super("Không tìm thấy bài viết với id: " + id);
    }
}
