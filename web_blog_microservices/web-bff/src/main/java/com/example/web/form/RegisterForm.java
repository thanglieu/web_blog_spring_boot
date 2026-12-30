package com.example.web.form;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// [GIỮ] Như RegisterForm của bản modular, chỉ đổi package.
/** Dữ liệu form đăng ký và form thêm admin. */
public class RegisterForm {
    private String username;
    private String password;
    private String confirmPassword;
    private String name;
    private String email;
    private String gender;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birth;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirth() { return birth; }
    public void setBirth(LocalDate birth) { this.birth = birth; }
}
