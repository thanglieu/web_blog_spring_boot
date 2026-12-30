package com.example.demo.user;

/** Sự kiện phát ra khi xóa người dùng để module khác tự dọn dữ liệu của mình. */
public record UserDeleted(Long userId) {
}
