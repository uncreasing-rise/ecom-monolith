package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "price_alerts", schema = "public", uniqueConstraints = {
        @UniqueConstraint(name = "price_alerts_user_id_variant_id_key", columnNames = {"user_id", "variant_id"})
})
public class PriceAlert {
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
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @NotNull
    @Column(name = "target_price", nullable = false)
    private Long targetPrice;

    @NotNull
    @Column(name = "current_price", nullable = false)
    private Long currentPrice;

    @ColumnDefault("'ACTIVE'")
    @Column(name = "status", length = Integer.MAX_VALUE)
    private String status;

    @Column(name = "triggered_at")
    private OffsetDateTime triggeredAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

}