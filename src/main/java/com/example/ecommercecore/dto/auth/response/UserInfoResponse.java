package com.example.ecommercecore.dto.auth.response;

import com.example.ecommercecore.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {
    private UUID id;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String phone;
    private String gender;
    private String status;
    private Boolean isSeller;
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private Integer totalOrders;
    private Long totalSpent;
    private OffsetDateTime lastLoginAt;
    private OffsetDateTime createdAt;

    public UserInfoResponse(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.fullName = user.getFullName();
        this.avatarUrl = user.getAvatarUrl();
        this.phone = user.getPhone();
        this.gender = user.getGender();
        this.status = user.getStatus();
        this.isSeller = user.getIsSeller();
        this.emailVerified = user.getEmailVerified();
        this.phoneVerified = user.getPhoneVerified();
        this.totalOrders = user.getTotalOrders();
        this.totalSpent = user.getTotalSpent();
        this.lastLoginAt = user.getLastLoginAt();
        this.createdAt = user.getCreatedAt();
    }
}
