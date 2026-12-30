package com.example.web.dto;

import java.io.Serializable;

// [GIỮ] Như CurrentUser của bản modular (user.CurrentUser), là bản sao trong web-bff vì không dùng chung mã.
/** Người dùng đang đăng nhập, lưu trong session của giao diện. */
public record CurrentUser(Long id, String username, String name, Role role) implements Serializable {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
