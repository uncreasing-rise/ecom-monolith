package com.example.ecommercecore.repository;

import com.example.ecommercecore.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ShopRepository extends JpaRepository<Shop, UUID> {
    Optional<Shop> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
