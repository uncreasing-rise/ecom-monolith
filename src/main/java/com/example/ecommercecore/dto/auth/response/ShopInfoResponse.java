package com.example.ecommercecore.dto.auth.response;

import com.example.ecommercecore.entity.Shop;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShopInfoResponse {
    private UUID id;
    private String name;
    private String slug;
    private String logoUrl;
    private String bannerUrl;
    private String status;
    private Integer followersCount;
    private Double ratingAvg;
    private Integer ratingCount;
    private OffsetDateTime createdAt;

    public ShopInfoResponse(Shop shop) {
        this.id = shop.getId();
        this.name = shop.getName();
        this.slug = shop.getSlug();
        this.logoUrl = shop.getLogoUrl();
        this.bannerUrl = shop.getBannerUrl();
        this.status = shop.getStatus();
        this.followersCount = shop.getFollowersCount();
        this.ratingAvg = shop.getRatingAvg() == null ? 0.0 : shop.getRatingAvg().doubleValue();
        this.ratingCount = shop.getRatingCount();
        this.createdAt = shop.getCreatedAt();
    }
}
