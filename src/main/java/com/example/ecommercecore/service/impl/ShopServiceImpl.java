package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.dto.shop.request.CreateShopRequest;
import com.example.ecommercecore.dto.shop.request.UpdateShopRequest;
import com.example.ecommercecore.dto.shop.response.ShopResponse;
import com.example.ecommercecore.entity.Shop;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.repository.ShopRepository;
import com.example.ecommercecore.repository.UserRepository;
import com.example.ecommercecore.service.ShopService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class ShopServiceImpl implements ShopService {

    private final ShopRepository shopRepo;
    private final UserRepository userRepo;

    public ShopServiceImpl(ShopRepository shopRepo, UserRepository userRepo) {
        this.shopRepo = shopRepo;
        this.userRepo = userRepo;
    }

    @Override
    public ShopResponse createShop(String ownerEmail, CreateShopRequest req) {
        User owner = userRepo.findByEmail(ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại"));

        if (shopRepo.existsBySlug(req.getSlug())) {
            throw new IllegalArgumentException("Slug đã tồn tại");
        }

        Shop s = new Shop();
        s.setOwnerUser(owner);
        s.setName(req.getName());
        s.setSlug(req.getSlug());
        s.setDescription(req.getDescription());
        s.setLogoUrl(req.getLogoUrl());
        s.setBannerUrl(req.getBannerUrl());
        s.setThemeColor(req.getThemeColor());
        s.setAnnouncement(req.getAnnouncement());
        s.setRatingAvg(BigDecimal.ZERO);
        s.setRatingCount(0);
        s.setStatus("ACTIVE");
        s.setShopType("NORMAL");
        s.setFollowersCount(0);
        s.setResponseRate(BigDecimal.ZERO);
        s.setResponseTimeHours(24);
        s.setCreatedAt(OffsetDateTime.now());
        s.setUpdatedAt(OffsetDateTime.now());
        Shop saved = shopRepo.save(s);

        // nâng user thành seller
        if (owner.getIsSeller() == null || !owner.getIsSeller()) {
            owner.setIsSeller(true);
            owner.setUpdatedAt(OffsetDateTime.now());
            userRepo.save(owner);
        }

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ShopResponse getPublicBySlug(String slug) {
        Shop s = shopRepo.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new IllegalArgumentException("Shop không tồn tại"));
        return toDto(s);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShopResponse> searchPublic(String q, Pageable pageable) {
        if (q == null || q.isBlank()) {
            return shopRepo.findAllByDeletedAtIsNull(pageable).map(this::toDto);
        }
        return shopRepo.findByNameContainingIgnoreCaseAndDeletedAtIsNull(q.trim(), pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShopResponse> listMyShops(String ownerEmail, Pageable pageable) {
        return shopRepo.findByOwnerUser_EmailAndDeletedAtIsNull(ownerEmail, pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ShopResponse getMyShopById(String ownerEmail, UUID shopId) {
        Shop s = shopRepo.findByIdAndOwnerUser_EmailAndDeletedAtIsNull(shopId, ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Shop không tồn tại hoặc không thuộc về bạn"));
        return toDto(s);
    }

    @Override
    public ShopResponse updateMyShop(String ownerEmail, UUID shopId, UpdateShopRequest req) {
        Shop s = shopRepo.findByIdAndOwnerUser_EmailAndDeletedAtIsNull(shopId, ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Shop không tồn tại hoặc không thuộc về bạn"));

        if (req.getName() != null)         s.setName(req.getName());
        if (req.getDescription() != null)  s.setDescription(req.getDescription());
        if (req.getLogoUrl() != null)      s.setLogoUrl(req.getLogoUrl());
        if (req.getBannerUrl() != null)    s.setBannerUrl(req.getBannerUrl());
        if (req.getThemeColor() != null)   s.setThemeColor(req.getThemeColor());
        if (req.getAnnouncement() != null) s.setAnnouncement(req.getAnnouncement());

        s.setUpdatedAt(OffsetDateTime.now());
        return toDto(shopRepo.save(s));
    }

    @Override
    public ShopResponse updateStatusByOwner(String ownerEmail, UUID shopId, String status) {
        Shop s = shopRepo.findByIdAndOwnerUser_EmailAndDeletedAtIsNull(shopId, ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Shop không tồn tại hoặc không thuộc về bạn"));

        String st = status.toUpperCase(Locale.ROOT);
        if (!st.equals("ACTIVE") && !st.equals("SUSPENDED") && !st.equals("DELETED")) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ");
        }

        s.setStatus(st);
        if (st.equals("DELETED")) {
            s.setDeletedAt(OffsetDateTime.now());
        }
        s.setUpdatedAt(OffsetDateTime.now());
        return toDto(shopRepo.save(s));
    }

    @Override
    public void softDeleteMyShop(String ownerEmail, UUID shopId) {
        Shop s = shopRepo.findByIdAndOwnerUser_EmailAndDeletedAtIsNull(shopId, ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Shop không tồn tại hoặc không thuộc về bạn"));
        s.setStatus("DELETED");
        s.setDeletedAt(OffsetDateTime.now());
        s.setUpdatedAt(OffsetDateTime.now());
        shopRepo.save(s);
    }

    // ===== Helpers =====
    private ShopResponse toDto(Shop s) {
        return ShopResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .slug(s.getSlug())
                .description(s.getDescription())
                .logoUrl(s.getLogoUrl())
                .bannerUrl(s.getBannerUrl())
                .themeColor(s.getThemeColor())
                .announcement(s.getAnnouncement())
                .ratingAvg(s.getRatingAvg())
                .ratingCount(s.getRatingCount())
                .status(s.getStatus())
                .shopType(s.getShopType())
                .responseRate(s.getResponseRate())
                .responseTimeHours(s.getResponseTimeHours())
                .joinDate(s.getJoinDate())
                .followersCount(s.getFollowersCount())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .ownerEmail(s.getOwnerUser() != null ? s.getOwnerUser().getEmail() : null)
                .build();
    }
}
