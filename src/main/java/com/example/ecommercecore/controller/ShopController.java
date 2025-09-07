package com.example.ecommercecore.controller;

import com.example.ecommercecore.api.ApiResponse;
import com.example.ecommercecore.dto.shop.request.CreateShopRequest;
import com.example.ecommercecore.entity.Shop;
import com.example.ecommercecore.helper.Helper;
import com.example.ecommercecore.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shops")
public class ShopController {

    private final ShopService shopService;
    private final Helper helper;

    public ShopController(ShopService shopService, Helper helper) {
        this.shopService = shopService;
        this.helper = helper;
    }

    @Operation(summary = "Register a new shop")
    @PostMapping
    public ResponseEntity<ApiResponse<Shop>> createShop(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody CreateShopRequest req
    ) {
        if (principal == null) return helper.unauthorized();
        Shop shop = shopService.createShop(principal.getUsername(), req);
        return helper.created("shop.create.success", null, shop);
    }
}
