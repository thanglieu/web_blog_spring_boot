package com.example.web.client;

import com.example.web.dto.LoginRequest;
import com.example.web.dto.LoginResponse;
import com.example.web.dto.PageDto;
import com.example.web.dto.RegisterRequest;
import com.example.web.dto.UserProfile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Optional;

// [MỚI] Thay cho UserService của bản modular: mỗi hàm là một lời gọi HTTP tới user-service.
@Component
public class UserClient extends BackendClient {

    public record LoginOutcome(LoginResponse response, String error) {
        public boolean success() {
            return response != null;
        }
    }

    public UserClient(@Value("${services.user.url}") String baseUrl) {
        super(baseUrl);
    }

    public LoginOutcome login(String username, String password) {
        try {
            LoginResponse body = client.post().uri("/auth/login")
                    .body(new LoginRequest(username, password))
                    .retrieve().body(LoginResponse.class);
            return new LoginOutcome(body, null);
        } catch (HttpClientErrorException.Unauthorized e) {
            String text = e.getResponseBodyAsString();
            return new LoginOutcome(null, text.contains("UNKNOWN_USER") ? "UNKNOWN_USER" : "WRONG_PASSWORD");
        }
    }

    public boolean usernameExists(String username) {
        Boolean exists = client.get().uri("/users/exists?username={u}", username)
                .retrieve().body(Boolean.class);
        return Boolean.TRUE.equals(exists);
    }

    public void register(RegisterRequest request) {
        client.post().uri("/users").body(request).retrieve().toBodilessEntity();
    }

    public Optional<UserProfile> profile(Long id) {
        try {
            return Optional.ofNullable(client.get().uri("/users/{id}", id).retrieve().body(UserProfile.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    public List<UserProfile> ranking() {
        return client.get().uri("/users/ranking").retrieve()
                .body(new ParameterizedTypeReference<List<UserProfile>>() { });
    }

    public Page<UserProfile> search(String keyword, int page, int size) {
        PageDto<UserProfile> dto = client.get()
                .uri("/users/search?keyword={k}&page={p}&size={s}", keyword, page, size)
                .retrieve().body(new ParameterizedTypeReference<PageDto<UserProfile>>() { });
        return dto.toPage();
    }

    // ---------- quản trị (cần token ADMIN) ----------

    public List<UserProfile> listAll(String token) {
        return call(() -> client.get().uri("/admin/users").headers(bearer(token)).retrieve()
                .body(new ParameterizedTypeReference<List<UserProfile>>() { }));
    }

    public List<UserProfile> admins(String token) {
        return call(() -> client.get().uri("/admin/admins").headers(bearer(token)).retrieve()
                .body(new ParameterizedTypeReference<List<UserProfile>>() { }));
    }

    public void createAdmin(String token, RegisterRequest request) {
        call(() -> client.post().uri("/admin/admins").headers(bearer(token)).body(request)
                .retrieve().toBodilessEntity());
    }

    public void delete(String token, Long id) {
        call(() -> client.delete().uri("/admin/users/{id}", id).headers(bearer(token))
                .retrieve().toBodilessEntity());
    }
}
