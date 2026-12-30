package com.example.user.api;

// [MỚI] Kết quả đăng nhập: JWT cộng thông tin người dùng.
public record LoginResponse(String token, CurrentUser user) {
}
