package com.example.web.client;

// [MỚI] Modular không có token nên không có tình huống này.
/** Token thiếu, hết hạn hoặc không đủ quyền. Giao diện đưa người dùng về trang đăng nhập. */
public class UnauthorizedException extends RuntimeException {
}
