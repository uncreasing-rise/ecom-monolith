package com.example.ecommercecore.repository;

import com.example.ecommercecore.entity.Favorite;
import com.example.ecommercecore.entity.FavoriteId;

import java.util.UUID;

public interface FavoriteRepository extends org.springframework.data.jpa.repository.JpaRepository<Favorite, FavoriteId> {

    boolean existsByUserIdAndProductId(UUID userId, UUID productId);

    void deleteByUserIdAndProductId(UUID userId, UUID productId);

    @org.springframework.data.jpa.repository.Query("""
            select f.product.id from Favorite f
            where f.user.id = :userId
            order by f.createdAt desc
            """)
    java.util.List<UUID> findProductIdsByUserId(@org.springframework.data.repository.query.Param("userId") UUID userId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("""
            update Favorite f
            set f.collectionName = :collection
            where f.user.id = :userId and f.product.id = :productId
            and (:collection is not null and f.collectionName <> :collection)
            """)
    int updateCollectionIfChanged(@org.springframework.data.repository.query.Param("userId") UUID userId,
                                  @org.springframework.data.repository.query.Param("productId") UUID productId,
                                  @org.springframework.data.repository.query.Param("collection") String collection);
}

