package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.net.InetAddress;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "device_tokens", schema = "public", indexes = {
        @Index(name = "idx_device_tokens_user", columnList = "user_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "device_tokens_token_key", columnNames = {"token"})
})
public class DeviceToken {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @Column(name = "token", nullable = false, length = Integer.MAX_VALUE)
    private String token;

    @NotNull
    @Column(name = "platform", nullable = false, length = Integer.MAX_VALUE)
    private String platform;

    @Column(name = "device_model", length = Integer.MAX_VALUE)
    private String deviceModel;

    @Column(name = "app_version", length = Integer.MAX_VALUE)
    private String appVersion;

    @ColumnDefault("true")
    @Column(name = "active")
    private Boolean active;

    @Column(name = "last_ip")
    private InetAddress lastIp;

    @Column(name = "last_seen_at")
    private OffsetDateTime lastSeenAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

}