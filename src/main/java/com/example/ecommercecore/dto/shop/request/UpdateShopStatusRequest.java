package com.example.ecommercecore.dto.shop.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateShopStatusRequest {
    @NotBlank
    private String status; // ACTIVE | SUSPENDED | DELETED
}
