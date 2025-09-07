package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "product_recommendations", schema = "public", indexes = {
        @Index(name = "idx_recommendations_user", columnList = "user_id, score, expires_at")
})
public class ProductRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id")
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull
    @ColumnDefault("0.0")
    @Column(name = "score", nullable = false, precision = 3, scale = 2)
    private BigDecimal score;

    @NotNull
    @Column(name = "reason", nullable = false, length = Integer.MAX_VALUE)
    private String reason;

    @ColumnDefault("'collaborative_filtering'")
    @Column(name = "algorithm", length = Integer.MAX_VALUE)
    private String algorithm;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "generated_at", nullable = false)
    private OffsetDateTime generatedAt;

    @ColumnDefault("(now() + '7 days'::interval)")
    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

}