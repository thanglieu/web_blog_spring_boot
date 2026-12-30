package com.example.demo.user.internal;

import com.example.demo.user.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;
    private String name;
    private String email;
    private String gender;
    private LocalDate birth;
    private int mark;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    protected User() {
    }

    public User(String username, String password, String name, String email, String gender, LocalDate birth) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.gender = gender;
        this.birth = birth;
        this.mark = 0;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getGender() { return gender; }
    public LocalDate getBirth() { return birth; }
    public int getMark() { return mark; }
    public void setMark(int mark) { this.mark = mark; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
