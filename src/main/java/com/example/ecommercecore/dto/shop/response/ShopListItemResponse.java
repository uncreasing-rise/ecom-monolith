package com.example.ecommercecore.dto.shop.response;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class ShopListItemResponse {
    private UUID id;
    private String name;
    private String slug;
    private String logoUrl;
    private String bannerUrl;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Integer followersCount;
    private String status;
}
