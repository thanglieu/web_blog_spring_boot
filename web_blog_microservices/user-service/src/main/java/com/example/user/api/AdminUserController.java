package com.example.user.api;

import com.example.user.domain.Role;
import com.example.user.domain.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [MỚI] Tách từ AdminController modular (phần người dùng và quản trị viên). Modular không kiểm tra quyền;
// nay SecurityConfig yêu cầu role ADMIN trong token.
/** Các endpoint này yêu cầu token có role ADMIN (cấu hình trong SecurityConfig). */
@RestController
class AdminUserController {
    private final UserService users;

    AdminUserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/admin/users")
    List<UserProfile> all() {
        return users.findAll();
    }

    @DeleteMapping("/admin/users/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        users.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/admins")
    List<UserProfile> admins() {
        return users.findAdmins();
    }

    @PostMapping("/admin/admins")
    ResponseEntity<UserProfile> createAdmin(@RequestBody RegisterRequest r) {
        return ResponseEntity.status(201).body(users.create(r.username(), r.password(), r.name(),
                r.email(), null, null, Role.ADMIN));
    }
}
