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
@Table(name = "products", schema = "public", indexes = {
        @Index(name = "ux_products_slug_live", columnList = "slug", unique = true),
        @Index(name = "idx_products_shop_status_created", columnList = "shop_id, status, created_at"),
        @Index(name = "idx_products_status", columnList = "status")
})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @NotNull
    @Column(name = "slug", nullable = false, length = Integer.MAX_VALUE)
    private String slug;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @Column(name = "description", length = Integer.MAX_VALUE)
    private String description;

    @NotNull
    @ColumnDefault("'DRAFT'")
    @Column(name = "status", nullable = false, length = Integer.MAX_VALUE)
    private String status;

    @Column(name = "brand", length = Integer.MAX_VALUE)
    private String brand;

    @ColumnDefault("'NEW'")
    @Column(name = "condition", length = Integer.MAX_VALUE)
    private String condition;

    @Column(name = "origin_country", length = Integer.MAX_VALUE)
    private String originCountry;

    @ColumnDefault("0")
    @Column(name = "warranty_months")
    private Integer warrantyMonths;

    @ColumnDefault("0")
    @Column(name = "weight_grams")
    private Integer weightGrams;

    @ColumnDefault("'{}'")
    @Column(name = "dimensions_json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> dimensionsJson;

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

    @NotNull
    @ColumnDefault("0")
    @Column(name = "version", nullable = false)
    private Long version;

}