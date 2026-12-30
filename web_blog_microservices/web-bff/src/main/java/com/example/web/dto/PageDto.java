package com.example.web.dto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

// [MỚI] Modular truyền Page<T> trực tiếp. Nay Page đi qua mạng dưới dạng JSON thuần, BFF dựng lại bằng toPage().
/** Trang kết quả JSON từ các service; toPage() dựng lại Page để template dùng như cũ. */
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public Page<T> toPage() {
        return new PageImpl<>(content, PageRequest.of(page, Math.max(size, 1)), totalElements);
    }
}
