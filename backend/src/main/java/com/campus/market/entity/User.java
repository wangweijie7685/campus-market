package com.campus.market.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, length = 30)
    private String username;      // 学号
    @Column(nullable = false, length = 50)
    private String nickname;
    @Column(nullable = false, length = 100)
    private String password;      // BCrypt
    @Column(nullable = false, length = 20)
    private String role = "STUDENT";   // STUDENT / ADMIN
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";  // ACTIVE / DISABLED
    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();

    public User() {}
    public User(String username, String nickname, String password) {
        this.username = username; this.nickname = nickname; this.password = password;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
