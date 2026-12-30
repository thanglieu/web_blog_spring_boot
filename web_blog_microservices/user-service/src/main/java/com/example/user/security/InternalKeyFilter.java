package com.example.user.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// [MỚI] Bảo vệ API chỉ dành cho service gọi service. Modular không cần vì gọi hàm trong cùng tiến trình.
/** Chặn /internal/** nếu thiếu khóa nội bộ; chỉ service trong hệ thống biết khóa này. */
@Component
class InternalKeyFilter extends OncePerRequestFilter {
    private final String key;

    InternalKeyFilter(@Value("${app.internal-key}") String key) {
        this.key = key;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/internal/") && !key.equals(request.getHeader("X-Internal-Key"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}
