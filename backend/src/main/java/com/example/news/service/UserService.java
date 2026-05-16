package com.example.news.service;

import com.example.news.entity.User;
import com.example.news.repository.UserRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(input, input)
            .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + input));
        
        if (user.isLocked()) {
            if (user.getLockTime() != null && user.getLockTime().plusMinutes(30).isBefore(LocalDateTime.now())) {
                user.setLocked(false);
                user.setFailedAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
            } else {
                throw new RuntimeException("账户已被锁定，请稍后再试");
            }
        }

        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            true, // enabled
            true, // accountNonExpired
            true, // credentialsNonExpired
            !user.isLocked(), // accountNonLocked
            Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(user.getRole()))
        );
    }
    
    @org.springframework.transaction.annotation.Transactional
    public void loginFailed(String username) {
        userRepository.findByUsernameOrEmail(username, username).ifPresent(user -> {
            if (!user.isLocked()) {
                if (user.getFailedAttempts() < 5) {
                    user.setFailedAttempts(user.getFailedAttempts() + 1);
                    if (user.getFailedAttempts() >= 5) {
                        user.setLocked(true);
                        user.setLockTime(LocalDateTime.now());
                    }
                    userRepository.save(user);
                }
            }
        });
    }

    public Integer getRemainingAttempts(String username) {
        return userRepository.findByUsernameOrEmail(username, username)
                .map(user -> 5 - user.getFailedAttempts())
                .orElse(null);
    }

    @org.springframework.transaction.annotation.Transactional
    public void loginSucceeded(String username) {
        userRepository.findByUsernameOrEmail(username, username).ifPresent(user -> {
            user.setFailedAttempts(0);
            user.setLocked(false);
            user.setLockTime(null);
            userRepository.save(user);
        });
    }

    public void registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_ADMIN"); // Default to admin
        userRepository.save(user);
    }

    public void changePassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    public boolean checkPassword(String username, String currentPassword) {
         User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
         return passwordEncoder.matches(currentPassword, user.getPassword());
    }
}
