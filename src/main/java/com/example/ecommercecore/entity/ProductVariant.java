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
@Table(name = "product_variants", schema = "public", indexes = {
        @Index(name = "ux_variants_sku_live", columnList = "sku", unique = true),
        @Index(name = "idx_variants_product_status_price", columnList = "product_id, status, price"),
        @Index(name = "idx_variants_product", columnList = "product_id"),
        @Index(name = "idx_variants_status", columnList = "status")
})
public class ProductVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull
    @Column(name = "sku", nullable = false, length = Integer.MAX_VALUE)
    private String sku;

    @NotNull
    @Column(name = "price", nullable = false)
    private Long price;

    @Column(name = "compare_at_price")
    private Long compareAtPrice;

    @Column(name = "barcode", length = Integer.MAX_VALUE)
    private String barcode;

    @ColumnDefault("0")
    @Column(name = "weight_grams")
    private Integer weightGrams;

    @ColumnDefault("5")
    @Column(name = "stock_threshold")
    private Integer stockThreshold;

    @NotNull
    @ColumnDefault("'ACTIVE'")
    @Column(name = "status", nullable = false, length = Integer.MAX_VALUE)
    private String status;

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