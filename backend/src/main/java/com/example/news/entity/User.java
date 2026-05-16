package com.example.news.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String role; // ROLE_USER, ROLE_ADMIN

    private boolean locked = false;

    private int failedAttempts = 0;

    private LocalDateTime lockTime;

    @PrePersist
    public void prePersist() {
        if (this.role == null) {
            this.role = "ROLE_ADMIN"; // Default to admin for this system as per requirements "Login to news management backend"
        }
    }
}
