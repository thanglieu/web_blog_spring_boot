package com.example.demo.user;

import java.time.LocalDate;

public record UserProfile(Long id, String username, String name, String email,
                          String gender, LocalDate birth, int mark, Role role) {
}
