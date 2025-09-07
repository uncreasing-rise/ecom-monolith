// src/main/java/com/example/ecommercecore/controller/CustomerController.java
package com.example.ecommercecore.controller;

import com.example.ecommercecore.api.ApiResponse;
import com.example.ecommercecore.dto.customer.request.ChangePasswordRequest;
import com.example.ecommercecore.dto.customer.request.CreateAddressRequest;
import com.example.ecommercecore.dto.customer.request.UpdateProfileRequest;
import com.example.ecommercecore.dto.customer.response.AddressResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;
import com.example.ecommercecore.helper.Helper;
import com.example.ecommercecore.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/customers")
@Validated
@Tag(name = "Customer", description = "Customer self-service endpoints")
public class CustomerController {

    private final CustomerService customerService;
    private final Helper helper;

    public CustomerController(CustomerService customerService, Helper helper) {
        this.customerService = customerService;
        this.helper = helper;
    }

    /* ===================== PROFILE ===================== */

    @Operation(summary = "Get current user info")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> me(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) return helper.unauthorized();
        UserInfoResponse info = customerService.getProfileByEmail(principal.getUsername());
        return helper.ok("customer.profile.get.success", null, info);
    }

    @Operation(summary = "Update current user profile")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> updateProfile(@AuthenticationPrincipal UserDetails principal,
                                                                       @Valid @RequestBody UpdateProfileRequest body) {
        if (principal == null) return helper.unauthorized();
        UserInfoResponse updated = customerService.updateProfile(principal.getUsername(), body);
        return helper.ok("customer.profile.update.success", null, updated);
    }

    @Operation(summary = "Change password")
    @PostMapping("/me/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@AuthenticationPrincipal UserDetails principal,
                                                            @Valid @RequestBody ChangePasswordRequest body) {
        if (principal == null) return helper.unauthorized();
        customerService.changePassword(principal.getUsername(), body.getOldPassword(), body.getNewPassword());
        return helper.ok("customer.password.change.success", null);
    }

    /* ===================== ADDRESSES ===================== */

    @Operation(summary = "List addresses")
    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> listAddresses(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) return helper.unauthorized();
        List<AddressResponse> list = customerService.listAddresses(principal.getUsername());
        return helper.ok("customer.address.list.success", null, list);
    }

    @Operation(summary = "Add address")
    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(@AuthenticationPrincipal UserDetails principal,
                                                                   @Valid @RequestBody CreateAddressRequest body) {
        if (principal == null) return helper.unauthorized();
        AddressResponse dto = customerService.addAddress(principal.getUsername(), body);
        return helper.created("customer.address.create.success", null, dto);
    }

    @Operation(summary = "Update address")
    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(@AuthenticationPrincipal UserDetails principal,
                                                                      @PathVariable UUID addressId,
                                                                      @Valid @RequestBody CreateAddressRequest body) {
        if (principal == null) return helper.unauthorized();
        AddressResponse dto = customerService.updateAddress(principal.getUsername(), addressId, body);
        return helper.ok("customer.address.update.success", null, dto);
    }

    @Operation(summary = "Set default address")
    @PostMapping("/addresses/{addressId}/default")
    public ResponseEntity<ApiResponse<Void>> setDefaultAddress(@AuthenticationPrincipal UserDetails principal,
                                                               @PathVariable UUID addressId) {
        if (principal == null) return helper.unauthorized();
        customerService.setDefaultAddress(principal.getUsername(), addressId);
        return helper.ok("customer.address.default.success", null);
    }

    @Operation(summary = "Delete address")
    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@AuthenticationPrincipal UserDetails principal,
                                                           @PathVariable UUID addressId) {
        if (principal == null) return helper.unauthorized();
        customerService.deleteAddress(principal.getUsername(), addressId);
        return helper.ok("customer.address.delete.success", null);
    }

    /* ===================== FAVORITES ===================== */

    @Operation(summary = "List favorite product IDs")
    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<List<UUID>>> listFavorites(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) return helper.unauthorized();
        List<UUID> list = customerService.listFavoriteProductIds(principal.getUsername());
        return helper.ok("customer.favorite.list.success", null, list);
    }

    @Operation(summary = "Add favorite")
    @PostMapping("/favorites/{productId}")
    public ResponseEntity<ApiResponse<Void>> addFavorite(@AuthenticationPrincipal UserDetails principal,
                                                         @PathVariable UUID productId,
                                                         @RequestParam(required = false, defaultValue = "default")
                                                         String collectionName) {
        if (principal == null) return helper.unauthorized();
        customerService.addFavorite(principal.getUsername(), productId, collectionName);
        return helper.created("customer.favorite.add.success", null);
    }

    @Operation(summary = "Remove favorite")
    @DeleteMapping("/favorites/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(@AuthenticationPrincipal UserDetails principal,
                                                            @PathVariable UUID productId) {
        if (principal == null) return helper.unauthorized();
        customerService.removeFavorite(principal.getUsername(), productId);
        return helper.ok("customer.favorite.remove.success", null);
    }

    /* ===================== SHOP FOLLOWS ===================== */

    @Operation(summary = "Follow a shop")
    @PostMapping("/shops/{shopId}/follow")
    public ResponseEntity<ApiResponse<Void>> followShop(@AuthenticationPrincipal UserDetails principal,
                                                        @PathVariable UUID shopId) {
        if (principal == null) return helper.unauthorized();
        customerService.followShop(principal.getUsername(), shopId);
        return helper.created("customer.follow.add.success", null);
    }

    @Operation(summary = "Unfollow a shop")
    @DeleteMapping("/shops/{shopId}/follow")
    public ResponseEntity<ApiResponse<Void>> unfollowShop(@AuthenticationPrincipal UserDetails principal,
                                                          @PathVariable UUID shopId) {
        if (principal == null) return helper.unauthorized();
        customerService.unfollowShop(principal.getUsername(), shopId);
        return helper.ok("customer.follow.remove.success", null);
    }

    @Operation(summary = "Check follow status")
    @GetMapping("/shops/{shopId}/follow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> isFollowing(@AuthenticationPrincipal UserDetails principal,
                                                                        @PathVariable UUID shopId) {
        if (principal == null) return helper.unauthorized();
        boolean following = customerService.isFollowing(principal.getUsername(), shopId);
        Map<String, Object> payload = Map.of("following", following);
        return helper.ok("customer.follow.check.success", null, payload);
    }
}
