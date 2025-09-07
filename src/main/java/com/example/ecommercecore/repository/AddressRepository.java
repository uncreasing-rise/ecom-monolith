package com.example.ecommercecore.repository;

import com.example.ecommercecore.entity.Address;

import java.util.UUID;

public interface AddressRepository extends org.springframework.data.jpa.repository.JpaRepository<Address, UUID> {

    java.util.Optional<Address> findByUserIdAndId(UUID userId, UUID id);

    java.util.List<Address> findAllByUserIdOrderByIsDefaultDescUpdatedAtDesc(UUID userId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("""
            update Address a set a.isDefault = false
            where a.user.id = :userId
            """)
    void clearDefaultByUserId(@org.springframework.data.repository.query.Param("userId") UUID userId);
}
