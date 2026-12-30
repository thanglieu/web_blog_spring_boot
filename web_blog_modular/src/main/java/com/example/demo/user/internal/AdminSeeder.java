package com.example.demo.user.internal;

import com.example.demo.user.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Tạo tài khoản admin mặc định khi chưa có admin nào. */
@Component
class AdminSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    AdminSeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.findByRole(Role.ADMIN).isEmpty()) {
            User admin = new User("admin", encoder.encode("admin123"), "Super Admin",
                    "admin@example.com", null, null);
            admin.setRole(Role.ADMIN);
            users.save(admin);
        }
    }
}
