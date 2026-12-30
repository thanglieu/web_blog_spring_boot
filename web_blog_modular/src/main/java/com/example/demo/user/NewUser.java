package com.example.demo.user;

import java.time.LocalDate;

public record NewUser(String username, String rawPassword, String name, String email,
                      String gender, LocalDate birth, Role role) {
}
