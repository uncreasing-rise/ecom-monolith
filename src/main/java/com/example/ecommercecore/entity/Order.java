package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "orders", schema = "public", indexes = {
        @Index(name = "idx_orders_user_status_date", columnList = "user_id, status, created_at"),
        @Index(name = "idx_orders_shop_status", columnList = "shop_id, status")
})
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "user_id")
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @NotNull
    @ColumnDefault("'PENDING'")
    @Column(name = "status", nullable = false, length = Integer.MAX_VALUE)
    private String status;

    @NotNull
    @ColumnDefault("'VND'")
    @Column(name = "currency", nullable = false, length = Integer.MAX_VALUE)
    private String currency;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "subtotal", nullable = false)
    private Long subtotal;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "shipping_fee", nullable = false)
    private Long shippingFee;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "tax", nullable = false)
    private Long tax;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "discount", nullable = false)
    private Long discount;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "total", nullable = false)
    private Long total;

    @Column(name = "shipping_address")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> shippingAddress;

    @Column(name = "billing_address")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> billingAddress;

    @Column(name = "placed_at")
    private OffsetDateTime placedAt;

    @Column(name = "idempotency_key", length = Integer.MAX_VALUE)
    private String idempotencyKey;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

}