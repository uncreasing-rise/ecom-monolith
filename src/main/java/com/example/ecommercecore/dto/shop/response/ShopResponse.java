package com.example.ecommercecore.dto.shop.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Builder
public class ShopResponse {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private String logoUrl;
    private String bannerUrl;
    private String themeColor;
    private String announcement;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private String status;           // ACTIVE/SUSPENDED/DELETED
    private String shopType;         // NORMAL/MALL/PREFERRED
    private BigDecimal responseRate;
    private Integer responseTimeHours;
    private LocalDate joinDate;
    private Integer followersCount;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String ownerEmail;
}
