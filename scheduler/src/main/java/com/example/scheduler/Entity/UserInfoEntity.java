package com.example.scheduler.Entity;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "user_info")
@Data
public class UserInfoEntity implements UserDetails {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "user_id", columnDefinition = "CHAR(36)", nullable = false)
    private UUID userId;

    @Column(name = "user_name", columnDefinition = "VARCHAR(50)", nullable = false)
    private String username;

    @Column(name = "password_hash", columnDefinition = "VARCHAR(64)", nullable = false)
    private String passwordHash;

    @Column(name = "admin_rank", columnDefinition = "VARCHAR(2)", nullable = false)
    private String adminRank;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "created_by", columnDefinition = "CHAR(36)", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "updated_by", columnDefinition = "CHAR(36)")
    private UUID updatedBy;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null; // 必要に応じてロールや権限のリストを返す
    }

    // @Override
    // public String getUsername() {
    // return username; // ユーザー名を返す
    // }

    @Override
    public String getPassword() {
        return passwordHash; // ハッシュ化されたパスワードを返す
    }

}
