package com.example.user.api;

// [MỚI] Thân request JSON của /auth/login. Modular nhận @RequestParam username, password.
public record LoginRequest(String username, String password) {
}
