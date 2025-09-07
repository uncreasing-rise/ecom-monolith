// src/main/java/com/example/ecommercecore/service/CustomerService.java
package com.example.ecommercecore.service;

import com.example.ecommercecore.dto.customer.request.CreateAddressRequest;
import com.example.ecommercecore.dto.customer.request.UpdateProfileRequest;
import com.example.ecommercecore.dto.customer.response.AddressResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;

import java.util.List;
import java.util.UUID;

public interface CustomerService {
    UserInfoResponse getProfileByEmail(String email);
    UserInfoResponse updateProfile(String email, UpdateProfileRequest req);
    void changePassword(String email, String oldPassword, String newPassword);

    AddressResponse addAddress(String email, CreateAddressRequest req);
    AddressResponse updateAddress(String email, UUID addressId, CreateAddressRequest req);
    void setDefaultAddress(String email, UUID addressId);
    void deleteAddress(String email, UUID addressId);
    List<AddressResponse> listAddresses(String email);

    void addFavorite(String email, UUID productId, String collectionName);
    void removeFavorite(String email, UUID productId);
    List<UUID> listFavoriteProductIds(String email);

    void followShop(String email, UUID shopId);
    void unfollowShop(String email, UUID shopId);
    boolean isFollowing(String email, UUID shopId);
}
