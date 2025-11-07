package com.yourcompany.openplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 应用实体
 */
@Data
@Entity
@Table(name = "applications")
@EntityListeners(AuditingEntityListener.class)
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Column(nullable = false, name = "app_name", length = 100)
    private String appName;

    @Column(name = "app_description", columnDefinition = "TEXT")
    private String appDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "app_type")
    private AppType appType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppStatus status = AppStatus.ACTIVE;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private List<ApiKey> apiKeys = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum AppType {
        WEB,     // Web应用
        MOBILE,  // 移动应用
        SERVER   // 服务端应用
    }

    public enum AppStatus {
        ACTIVE,    // 激活
        INACTIVE   // 未激活
    }
}
