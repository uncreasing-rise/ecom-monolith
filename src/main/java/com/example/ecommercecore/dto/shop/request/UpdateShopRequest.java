package com.example.ecommercecore.dto.shop.request;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateShopRequest {
    private String name;
    private String description;
    private String logoUrl;
    private String bannerUrl;
    private String themeColor;
    private String announcement;
}
