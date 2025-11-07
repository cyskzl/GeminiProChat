package com.yourcompany.openplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * API Key 实体
 */
@Data
@Entity
@Table(name = "api_keys", indexes = {
    @Index(name = "idx_api_key", columnList = "apiKey")
})
@EntityListeners(AuditingEntityListener.class)
public class ApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "app_id", nullable = false)
    private Application application;

    @Column(nullable = false, unique = true, length = 64, name = "api_key")
    private String apiKey;

    @Column(nullable = false, length = 64, name = "api_secret")
    private String apiSecret;

    @Column(name = "rate_limit")
    private Integer rateLimit = 1000;  // 每分钟请求数

    @Column(name = "daily_quota")
    private Integer dailyQuota = 10000;  // 每日配额

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KeyStatus status = KeyStatus.ACTIVE;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum KeyStatus {
        ACTIVE,   // 激活
        REVOKED,  // 吊销
        EXPIRED   // 过期
    }
}
