package com.example.ecommercecore.repository;

import com.example.ecommercecore.entity.Shop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ShopRepository extends JpaRepository<Shop, UUID> {

    Optional<Shop> findBySlugAndDeletedAtIsNull(String slug);

    boolean existsBySlug(String slug);

    Page<Shop> findAllByDeletedAtIsNull(Pageable pageable);

    Page<Shop> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String q, Pageable pageable);

    Page<Shop> findByOwnerUser_EmailAndDeletedAtIsNull(String ownerEmail, Pageable pageable);

    Optional<Shop> findByIdAndOwnerUser_EmailAndDeletedAtIsNull(UUID id, String ownerEmail);
}
