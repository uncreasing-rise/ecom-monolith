package com.example.ecommercecore.repository;

import com.example.ecommercecore.entity.UserRole;
import com.example.ecommercecore.entity.UserRoleId;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    @Query("""
           select ur from UserRole ur
           join fetch ur.role r
           where ur.user.id = :userId
           """)
    List<UserRole> findAllByUserIdFetchRole(@Param("userId") UUID userId);
}
