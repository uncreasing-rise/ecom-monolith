package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "shops", schema = "public", indexes = {
        @Index(name = "ux_shops_slug_live", columnList = "slug", unique = true),
        @Index(name = "idx_shops_owner", columnList = "owner_user_id")
})
public class Shop {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User ownerUser;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "slug", nullable = false, length = Integer.MAX_VALUE)
    private String slug;

    @Column(name = "description", length = Integer.MAX_VALUE)
    private String description;

    @Column(name = "logo_url", length = Integer.MAX_VALUE)
    private String logoUrl;

    @Column(name = "banner_url", length = Integer.MAX_VALUE)
    private String bannerUrl;

    @ColumnDefault("'#ee4d2d'")
    @Column(name = "theme_color", length = Integer.MAX_VALUE)
    private String themeColor;

    @Column(name = "announcement", length = Integer.MAX_VALUE)
    private String announcement;

    @NotNull
    @ColumnDefault("0.0")
    @Column(name = "rating_avg", nullable = false, precision = 3, scale = 2)
    private BigDecimal ratingAvg;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "rating_count", nullable = false)
    private Integer ratingCount;

    @NotNull
    @ColumnDefault("'ACTIVE'")
    @Column(name = "status", nullable = false, length = Integer.MAX_VALUE)
    private String status;

    @ColumnDefault("'NORMAL'")
    @Column(name = "shop_type", length = Integer.MAX_VALUE)
    private String shopType;

    @ColumnDefault("0.0")
    @Column(name = "response_rate", precision = 5, scale = 4)
    private BigDecimal responseRate;

    @ColumnDefault("24")
    @Column(name = "response_time_hours")
    private Integer responseTimeHours;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "join_date")
    private LocalDate joinDate;

    @ColumnDefault("0")
    @Column(name = "followers_count")
    private Integer followersCount;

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