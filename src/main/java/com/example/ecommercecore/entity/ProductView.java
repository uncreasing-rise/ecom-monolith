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
@Table(name = "product_views", schema = "public", indexes = {
        @Index(name = "idx_product_views_product", columnList = "product_id, viewed_at"),
        @Index(name = "idx_product_views_user", columnList = "user_id, viewed_at")
})
public class ProductView {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "session_id", length = Integer.MAX_VALUE)
    private String sessionId;

    @Column(name = "ip_address")
    private InetAddress ipAddress;

    @Column(name = "referrer", length = Integer.MAX_VALUE)
    private String referrer;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "viewed_at", nullable = false)
    private OffsetDateTime viewedAt;

}