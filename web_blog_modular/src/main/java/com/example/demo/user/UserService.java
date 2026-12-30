package com.example.demo.user;

import com.example.demo.user.internal.User;
import com.example.demo.user.internal.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Cửa vào duy nhất của module user. */
@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final ApplicationEventPublisher events;

    public UserService(UserRepository users, PasswordEncoder encoder, ApplicationEventPublisher events) {
        this.users = users;
        this.encoder = encoder;
        this.events = events;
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
        return new LoginResult(
                new CurrentUser(user.getId(), user.getUsername(), user.getName(), user.getRole()), null);
    }

    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return users.existsByUsername(username);
    }

    public UserProfile create(NewUser input) {
        User user = new User(input.username(), encoder.encode(input.rawPassword()), input.name(),
                input.email(), input.gender(), input.birth());
        user.setRole(input.role() != null ? input.role() : Role.USER);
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

    /** Tra nhiều người dùng bằng một truy vấn. Id không tồn tại sẽ không có trong kết quả. */
    @Transactional(readOnly = true)
    public Map<Long, UserSummary> findSummaries(Collection<Long> ids) {
        Map<Long, UserSummary> result = new HashMap<>();
        for (User u : users.findAllById(ids)) {
            result.put(u.getId(), new UserSummary(u.getId(), u.getUsername(), u.getName()));
        }
        return result;
    }

    public void adjustMark(Long userId, int delta) {
        users.findById(userId).ifPresent(u -> {
            u.setMark(u.getMark() + delta);
            users.save(u);
        });
    }

    public void delete(Long id) {
        users.deleteById(id);
        events.publishEvent(new UserDeleted(id));
    }

    private static UserProfile toProfile(User u) {
        return new UserProfile(u.getId(), u.getUsername(), u.getName(), u.getEmail(),
                u.getGender(), u.getBirth(), u.getMark(), u.getRole());
    }
}
