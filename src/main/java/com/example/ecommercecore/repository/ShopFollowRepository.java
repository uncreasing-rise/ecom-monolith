package com.example.ecommercecore.repository;

import com.example.ecommercecore.entity.ShopFollow;
import com.example.ecommercecore.entity.ShopFollowId;

import java.util.UUID;

public interface ShopFollowRepository extends org.springframework.data.jpa.repository.JpaRepository<ShopFollow, ShopFollowId> {
    boolean existsByUserIdAndShopId(UUID userId, UUID shopId);
    void deleteByUserIdAndShopId(UUID userId, UUID shopId);
}