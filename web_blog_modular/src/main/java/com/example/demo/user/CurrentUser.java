package com.example.demo.user;

import java.io.Serializable;

/** Người dùng đang đăng nhập, lưu trong session thay cho entity. */
public record CurrentUser(Long id, String username, String name, Role role) implements Serializable {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
