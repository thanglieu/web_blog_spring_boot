package com.example.user.api;

import com.example.user.domain.Role;

// [ĐỔI] Modular lưu trong HttpSession. Nay nằm trong claim của JWT; web-bff giữ bản sao trong session.
public record CurrentUser(Long id, String username, String name, Role role) {
}
