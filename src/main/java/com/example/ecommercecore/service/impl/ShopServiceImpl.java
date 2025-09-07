package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.dto.shop.request.CreateShopRequest;
import com.example.ecommercecore.entity.Shop;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.repository.ShopRepository;
import com.example.ecommercecore.repository.UserRepository;
import com.example.ecommercecore.service.ShopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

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
    public Shop createShop(String ownerEmail, CreateShopRequest req) {
        User owner = userRepo.findByEmail(ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user"));

        if (shopRepo.existsBySlug(req.getSlug())) {
            throw new IllegalArgumentException("Slug đã tồn tại, vui lòng chọn slug khác");
        }

        Shop shop = new Shop();
        shop.setOwnerUser(owner);
        shop.setName(req.getName());
        shop.setSlug(req.getSlug());
        shop.setDescription(req.getDescription());
        shop.setLogoUrl(req.getLogoUrl());
        shop.setBannerUrl(req.getBannerUrl());
        shop.setThemeColor(req.getThemeColor());
        shop.setAnnouncement(req.getAnnouncement());
        shop.setRatingAvg(java.math.BigDecimal.ZERO);
        shop.setRatingCount(0);
        shop.setStatus("ACTIVE");
        shop.setFollowersCount(0);
        shop.setCreatedAt(OffsetDateTime.now());
        shop.setUpdatedAt(OffsetDateTime.now());
        owner.setIsSeller(true);
        userRepo.save(owner);
        return shopRepo.save(shop);
    }
}
