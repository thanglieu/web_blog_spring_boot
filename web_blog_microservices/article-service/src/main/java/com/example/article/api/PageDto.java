package com.example.article.api;

import org.springframework.data.domain.Page;

import java.util.List;

// [MỚI] Modular trả Page<T> của Spring Data thẳng cho template. Nay phải đổi thành JSON thuần để đi qua mạng.
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <T> PageDto<T> of(Page<T> p) {
        return new PageDto<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
