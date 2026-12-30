package com.example.web.dto;

import java.time.LocalDate;

public record RegisterRequest(String username, String password, String name, String email,
                              String gender, LocalDate birth) {
}
