package com.example.user.api;

import com.example.user.domain.Role;

import java.time.LocalDate;

// [GIỮ] Cùng cấu trúc như modular.
public record UserProfile(Long id, String username, String name, String email,
                          String gender, LocalDate birth, int mark, Role role) {
}
