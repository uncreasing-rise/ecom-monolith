package com.example.ecommercecore.controller;

import com.example.ecommercecore.api.ApiResponse;
import com.example.ecommercecore.dto.shop.request.CreateShopRequest;
import com.example.ecommercecore.dto.shop.request.UpdateShopRequest;
import com.example.ecommercecore.dto.shop.request.UpdateShopStatusRequest;
import com.example.ecommercecore.dto.shop.response.ShopResponse;
import com.example.ecommercecore.helper.Helper;
import com.example.ecommercecore.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/shops")
@Tag(name = "Shop", description = "Shop management endpoints")
public class ShopController {

    private final ShopService shopService;
    private final Helper helper;

    public ShopController(ShopService shopService, Helper helper) {
        this.shopService = shopService;
        this.helper = helper;
    }

    /* ===== Public ===== */

    @Operation(summary = "Get public shop by slug")
    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ShopResponse>> getPublic(@PathVariable String slug) {
        ShopResponse dto = shopService.getPublicBySlug(slug);
        return helper.ok("shop.public.get.success", null, dto);
    }

    @Operation(summary = "Search public shops")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ShopResponse>>> search(@RequestParam(required = false) String q,
                                                                  Pageable pageable) {
        Page<ShopResponse> page = shopService.searchPublic(q, pageable);
        return helper.ok("shop.public.search.success", null, page);
    }

    /* ===== Owner ===== */

    @Operation(summary = "Create my shop")
    @PostMapping("/me")
    public ResponseEntity<ApiResponse<ShopResponse>> createMyShop(@AuthenticationPrincipal UserDetails principal,
                                                                  @Valid @RequestBody CreateShopRequest req) {
        if (principal == null) return helper.unauthorized();
        ShopResponse dto = shopService.createShop(principal.getUsername(), req);
        return helper.created("shop.create.success", null, dto);
    }

    @Operation(summary = "List my shops")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Page<ShopResponse>>> listMyShops(@AuthenticationPrincipal UserDetails principal,
                                                                       Pageable pageable) {
        if (principal == null) return helper.unauthorized();
        Page<ShopResponse> page = shopService.listMyShops(principal.getUsername(), pageable);
        return helper.ok("shop.my.list.success", null, page);
    }

    @Operation(summary = "Get my shop by id")
    @GetMapping("/me/{id}")
    public ResponseEntity<ApiResponse<ShopResponse>> getMyShop(@AuthenticationPrincipal UserDetails principal,
                                                               @PathVariable UUID id) {
        if (principal == null) return helper.unauthorized();
        ShopResponse dto = shopService.getMyShopById(principal.getUsername(), id);
        return helper.ok("shop.my.get.success", null, dto);
    }

    @Operation(summary = "Update my shop")
    @PutMapping("/me/{id}")
    public ResponseEntity<ApiResponse<ShopResponse>> updateMyShop(@AuthenticationPrincipal UserDetails principal,
                                                                  @PathVariable UUID id,
                                                                  @Valid @RequestBody UpdateShopRequest req) {
        if (principal == null) return helper.unauthorized();
        ShopResponse dto = shopService.updateMyShop(principal.getUsername(), id, req);
        return helper.ok("shop.my.update.success", null, dto);
    }

    @Operation(summary = "Update my shop status (ACTIVE/SUSPENDED/DELETED)")
    @PatchMapping("/me/{id}/status")
    public ResponseEntity<ApiResponse<ShopResponse>> updateStatus(@AuthenticationPrincipal UserDetails principal,
                                                                  @PathVariable UUID id,
                                                                  @Valid @RequestBody UpdateShopStatusRequest req) {
        if (principal == null) return helper.unauthorized();
        ShopResponse dto = shopService.updateStatusByOwner(principal.getUsername(), id, req.getStatus());
        return helper.ok("shop.my.status.success", null, dto);
    }

    @Operation(summary = "Soft delete my shop")
    @DeleteMapping("/me/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMyShop(@AuthenticationPrincipal UserDetails principal,
                                                          @PathVariable UUID id) {
        if (principal == null) return helper.unauthorized();
        shopService.softDeleteMyShop(principal.getUsername(), id);
        return helper.ok("shop.my.delete.success", null);
    }
}
