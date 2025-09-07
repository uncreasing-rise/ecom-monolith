package com.example.ecommercecore.service;

import com.example.ecommercecore.dto.shop.request.CreateShopRequest;
import com.example.ecommercecore.entity.Shop;

public interface ShopService {
    Shop createShop(String ownerEmail, CreateShopRequest req);
}
