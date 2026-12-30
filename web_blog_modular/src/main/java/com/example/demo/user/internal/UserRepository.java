package com.example.demo.user.internal;

import com.example.demo.user.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    List<User> findAllByOrderByMarkDesc();
    Page<User> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
    boolean existsByUsername(String username);
    List<User> findByRole(Role role);
}
