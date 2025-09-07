package com.example.ecommercecore.service;

import com.example.ecommercecore.dto.shop.request.CreateShopRequest;
import com.example.ecommercecore.dto.shop.request.UpdateShopRequest;
import com.example.ecommercecore.dto.shop.response.ShopResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ShopService {

    ShopResponse createShop(String ownerEmail, CreateShopRequest req);

    ShopResponse getPublicBySlug(String slug);

    Page<ShopResponse> searchPublic(String q, Pageable pageable);

    Page<ShopResponse> listMyShops(String ownerEmail, Pageable pageable);

    ShopResponse getMyShopById(String ownerEmail, UUID shopId);

    ShopResponse updateMyShop(String ownerEmail, UUID shopId, UpdateShopRequest req);

    ShopResponse updateStatusByOwner(String ownerEmail, UUID shopId, String status);

    void softDeleteMyShop(String ownerEmail, UUID shopId);
}
