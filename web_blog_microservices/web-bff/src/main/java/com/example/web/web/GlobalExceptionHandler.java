package com.example.web.web;

import com.example.web.client.UnauthorizedException;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// [MỚI] Modular không có token hết hạn. Nay 401/403 từ service đưa người dùng về trang đăng nhập.
@ControllerAdvice
class GlobalExceptionHandler {

    /** Token hết hạn hoặc không đủ quyền: xóa phiên và về trang đăng nhập. */
    @ExceptionHandler(UnauthorizedException.class)
    String onUnauthorized(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
