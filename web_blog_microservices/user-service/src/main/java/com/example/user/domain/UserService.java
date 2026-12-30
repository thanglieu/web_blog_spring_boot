package com.example.user.domain;

import com.example.user.api.CurrentUser;
import com.example.user.api.UserProfile;
import com.example.user.api.UserSummary;
import com.example.user.messaging.OutboxWriter;
import com.example.user.messaging.UserDeleted;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/*
 * [ĐỔI so với modular]
 *  - Modular: UserService nhận ApplicationEventPublisher. Nay nhận OutboxWriter (xem delete()).
 *  - Modular: login trả LoginResult/CurrentUser là kiểu public của module. Nay là kiểu của lớp API.
 *  - Modular: findSummaries trả Map<Long, UserSummary>. Nay trả List để serialize thành JSON.
 * [GIỮ] Luật đăng nhập, tạo user, tìm kiếm, xếp hạng, adjustMark.
 */
@Service
@Transactional
public class UserService {
    public enum LoginFailure { UNKNOWN_USER, WRONG_PASSWORD }

    public record LoginResult(CurrentUser user, LoginFailure failure) {
        public boolean success() {
            return user != null;
        }
    }

    private final UserRepository users;
    private final PasswordEncoder encoder;
    // [ĐỔI] Modular: private final ApplicationEventPublisher events;
    private final OutboxWriter outbox;

    public UserService(UserRepository users, PasswordEncoder encoder, OutboxWriter outbox) {
        this.users = users;
        this.encoder = encoder;
        this.outbox = outbox;
    }

    @Transactional(readOnly = true)
    public LoginResult login(String username, String rawPassword) {
        Optional<User> found = users.findByUsername(username);
        if (found.isEmpty()) {
            return new LoginResult(null, LoginFailure.UNKNOWN_USER);
        }
        User user = found.get();
        if (!encoder.matches(rawPassword, user.getPassword())) {
            return new LoginResult(null, LoginFailure.WRONG_PASSWORD);
        }
        return new LoginResult(new CurrentUser(user.getId(), user.getUsername(), user.getName(), user.getRole()), null);
    }

    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return users.existsByUsername(username);
    }

    public UserProfile create(String username, String rawPassword, String name, String email,
                              String gender, LocalDate birth, Role role) {
        User user = new User(username, encoder.encode(rawPassword), name, email, gender, birth);
        user.setRole(role != null ? role : Role.USER);
        return toProfile(users.save(user));
    }

    @Transactional(readOnly = true)
    public Optional<UserProfile> findProfile(Long id) {
        return users.findById(id).map(UserService::toProfile);
    }

    @Transactional(readOnly = true)
    public List<UserProfile> findAll() {
        return users.findAll().stream().map(UserService::toProfile).toList();
    }

    @Transactional(readOnly = true)
    public List<UserProfile> findAdmins() {
        return users.findByRole(Role.ADMIN).stream().map(UserService::toProfile).toList();
    }

    @Transactional(readOnly = true)
    public List<UserProfile> ranking() {
        return users.findAllByOrderByMarkDesc().stream().map(UserService::toProfile).toList();
    }

    @Transactional(readOnly = true)
    public Page<UserProfile> searchByName(String keyword, Pageable pageable) {
        return users.findByNameContainingIgnoreCase(keyword, pageable).map(UserService::toProfile);
    }

    @Transactional(readOnly = true)
    public List<UserSummary> findSummaries(Collection<Long> ids) {
        return users.findAllById(ids).stream()
                .map(u -> new UserSummary(u.getId(), u.getUsername(), u.getName()))
                .toList();
    }

    /** [GIỮ] Nội dung như modular. [ĐỔI] Nay chỉ được gọi từ ArticleLikedConsumer (sự kiện), không còn gọi trực tiếp. */
    public void adjustMark(Long userId, int delta) {
        users.findById(userId).ifPresent(u -> {
            u.setMark(u.getMark() + delta);
            users.save(u);
        });
    }

    /**
     * Xóa user và ghi sự kiện vào outbox trong cùng một giao dịch.
     *
     * [ĐỔI] Modular: events.publishEvent(new UserDeleted(id)) chạy đồng bộ, listener của module article
     * xóa dữ liệu ngay trong transaction này. Nay: sự kiện đi qua Kafka nên article-service dọn sau một
     * khoảng trễ; trong lúc đó bài viết của user vẫn còn và hiển thị tên dự phòng.
     */
    public void delete(Long id) {
        users.deleteById(id);
        outbox.write("user-deleted", String.valueOf(id), new UserDeleted(id));
    }

    private static UserProfile toProfile(User u) {
        return new UserProfile(u.getId(), u.getUsername(), u.getName(), u.getEmail(),
                u.getGender(), u.getBirth(), u.getMark(), u.getRole());
    }
}
