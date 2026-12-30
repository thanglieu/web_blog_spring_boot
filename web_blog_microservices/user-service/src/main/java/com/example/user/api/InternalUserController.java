package com.example.user.api;

import com.example.user.domain.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [MỚI] Thay cho UserService.findSummaries mà module article gọi trực tiếp ở bản modular.
/** Dành cho service khác gọi vào, được bảo vệ bằng InternalKeyFilter. */
@RestController
class InternalUserController {
    private final UserService users;

    InternalUserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/internal/users/summaries")
    List<UserSummary> summaries(@RequestParam List<Long> ids) {
        return users.findSummaries(ids);
    }
}
