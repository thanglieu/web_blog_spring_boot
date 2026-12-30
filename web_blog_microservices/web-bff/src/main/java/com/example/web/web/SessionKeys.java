package com.example.web.web;

// [ĐỔI] Modular chỉ có CURRENT_USER. Thêm TOKEN để giữ JWT.
final class SessionKeys {
    static final String CURRENT_USER = "currentUser";
    static final String TOKEN = "token";

    private SessionKeys() {
    }
}
