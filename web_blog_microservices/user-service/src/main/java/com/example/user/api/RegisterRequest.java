package com.example.user.api;

import java.time.LocalDate;

// [MỚI] Thân request JSON. Modular dùng RegisterForm trong tầng web.
public record RegisterRequest(String username, String password, String name, String email,
                              String gender, LocalDate birth) {
}
