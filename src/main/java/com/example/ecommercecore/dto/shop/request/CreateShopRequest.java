package com.example.ecommercecore.dto.shop.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateShopRequest {

    @NotBlank(message = "Tên shop không được để trống")
    private String name;

    @NotBlank(message = "Slug không được để trống")
    private String slug;

    private String description;
    private String logoUrl;
    private String bannerUrl;
    private String themeColor = "#ee4d2d";
    private String announcement;
}
