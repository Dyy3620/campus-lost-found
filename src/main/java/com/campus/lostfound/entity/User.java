package com.campus.lostfound.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * 平台用户（学生/教师），支持注册、登录。
 */
@Entity
@Table(name = "t_user", uniqueConstraints = @UniqueConstraint(name = "uk_user_username", columnNames = "username"))
public class User {

    /** 主键，自增 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登录账号，唯一 */
    @Column(nullable = false, length = 40)
    private String username;

    /** BCrypt 加密后的密码，绝不保存明文 */
    @Column(nullable = false, length = 100)
    private String password;

    /** 真实姓名 */
    @Column(name = "real_name", nullable = false, length = 40)
    private String realName;

    /** 联系电话 */
    @Column(length = 30)
    private String phone;

    /** 角色：USER 普通用户 / ADMIN 管理员 */
    @Column(nullable = false, length = 20)
    private String role;

    /** 注册时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (role == null) {
            role = "USER";
        }
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public String getRoleLabel() {
        return isAdmin() ? "管理员" : "普通用户";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
