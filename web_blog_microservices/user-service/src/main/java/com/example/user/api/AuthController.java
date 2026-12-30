package com.example.user.api;

import com.example.user.domain.UserService;
import com.example.user.security.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// [MỚI] REST. Tương ứng MainController.loginSubmit của modular, nhưng trả JWT hoặc 401 thay vì ghi session.
// Thông báo lỗi tiếng Việt do web-bff dựng từ mã UNKNOWN_USER / WRONG_PASSWORD.
@RestController
class AuthController {
    private final UserService users;
    private final TokenService tokens;

    AuthController(UserService users, TokenService tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    /** 200 kèm JWT, hoặc 401 với mã lỗi UNKNOWN_USER / WRONG_PASSWORD. */
    @PostMapping("/auth/login")
    ResponseEntity<?> login(@RequestBody LoginRequest request) {
        UserService.LoginResult result = users.login(request.username(), request.password());
        if (!result.success()) {
            return ResponseEntity.status(401).body(Map.of("error", result.failure().name()));
        }
        return ResponseEntity.ok(new LoginResponse(tokens.issue(result.user()), result.user()));
    }
}
