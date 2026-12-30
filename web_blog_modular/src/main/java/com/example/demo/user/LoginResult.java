package com.example.demo.user;

public record LoginResult(CurrentUser user, LoginFailure failure) {
    public boolean success() {
        return user != null;
    }
}
