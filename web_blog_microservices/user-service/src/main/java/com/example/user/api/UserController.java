package com.example.user.api;

import com.example.user.domain.Role;
import com.example.user.domain.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [MỚI] REST. Gom phần người dùng của MainController modular: đăng ký, xếp hạng, tìm kiếm, xem hồ sơ.
// [GIỮ] Đăng ký công khai luôn tạo role USER (modular cũng truyền Role.USER); tạo admin chỉ qua /admin/admins.
@RestController
class UserController {
    private final UserService users;

    UserController(UserService users) {
        this.users = users;
    }

    @PostMapping("/users")
    ResponseEntity<?> register(@RequestBody RegisterRequest r) {
        if (users.usernameExists(r.username())) {
            return ResponseEntity.status(409).build();
        }
        // Đăng ký công khai luôn là USER; tạo admin phải qua /admin/admins.
        return ResponseEntity.status(201).body(users.create(r.username(), r.password(), r.name(),
                r.email(), r.gender(), r.birth(), Role.USER));
    }

    @GetMapping("/users/exists")
    boolean exists(@RequestParam String username) {
        return users.usernameExists(username);
    }

    @GetMapping("/users/ranking")
    List<UserProfile> ranking() {
        return users.ranking();
    }

    @GetMapping("/users/search")
    PageDto<UserProfile> search(@RequestParam String keyword,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "9") int size) {
        return PageDto.of(users.searchByName(keyword, PageRequest.of(page, size)));
    }

    @GetMapping("/users/{id}")
    ResponseEntity<UserProfile> get(@PathVariable Long id) {
        return users.findProfile(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(404).build());
    }
}
