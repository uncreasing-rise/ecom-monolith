// src/main/java/com/example/ecommercecore/service/impl/CustomerServiceImpl.java
package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.dto.customer.request.CreateAddressRequest;
import com.example.ecommercecore.dto.customer.request.UpdateProfileRequest;
import com.example.ecommercecore.dto.customer.response.AddressResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;
import com.example.ecommercecore.entity.Address;
import com.example.ecommercecore.entity.Favorite;
import com.example.ecommercecore.entity.ShopFollow;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.repository.AddressRepository;
import com.example.ecommercecore.repository.FavoriteRepository;
import com.example.ecommercecore.repository.ShopFollowRepository;
import com.example.ecommercecore.repository.UserRepository;
import com.example.ecommercecore.service.CustomerService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AddressRepository addressRepo;
    private final FavoriteRepository favoriteRepo;
    private final ShopFollowRepository shopFollowRepo;

    public CustomerServiceImpl(
            UserRepository userRepo,
            PasswordEncoder encoder,
            AddressRepository addressRepo,
            FavoriteRepository favoriteRepo,
            ShopFollowRepository shopFollowRepo
    ) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.addressRepo = addressRepo;
        this.favoriteRepo = favoriteRepo;
        this.shopFollowRepo = shopFollowRepo;
    }

    // ================= Profile =================

    @Override
    @Transactional(readOnly = true)
    public UserInfoResponse getProfileByEmail(String email) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        return new UserInfoResponse(u);
    }

    @Override
    public UserInfoResponse updateProfile(String email, UpdateProfileRequest req) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        if (req.getFullName() != null)  u.setFullName(req.getFullName());
        if (req.getPhone() != null)     u.setPhone(req.getPhone());
        if (req.getAvatarUrl() != null) u.setAvatarUrl(req.getAvatarUrl());
        if (req.getGender() != null)    u.setGender(req.getGender());
        if (req.getBio() != null)       u.setBio(req.getBio());
        if (req.getDateOfBirth() != null && !req.getDateOfBirth().isBlank()) {
            u.setDateOfBirth(LocalDate.parse(req.getDateOfBirth()));
        }
        userRepo.save(u);
        return getProfileByEmail(email);
    }

    @Override
    public void changePassword(String email, String oldPwd, String newPwd) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        if (!encoder.matches(oldPwd, u.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng");
        }
        u.setPasswordHash(encoder.encode(newPwd));
        userRepo.save(u);
    }

    // ================= Address book =================

    @Override
    public AddressResponse addAddress(String email, CreateAddressRequest req) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));

        if (req.isDefault()) {
            addressRepo.clearDefaultByUserId(u.getId());
        }

        Address entity = new Address();
        entity.setUser(u); // quan hệ ManyToOne<User>
        entity.setLabel(req.getLabel());
        entity.setReceiverName(req.getReceiverName());
        entity.setPhone(req.getPhone());
        entity.setCountryCode(nvl(req.getCountryCode(), "VN"));
        entity.setProvince(req.getProvince());
        entity.setDistrict(req.getDistrict());
        entity.setWard(req.getWard());
        entity.setLine1(req.getLine1());
        entity.setLine2(req.getLine2());
        entity.setPostalCode(req.getPostalCode());
        entity.setIsDefault(req.isDefault());

        Address saved = addressRepo.save(entity);
        return toDto(saved);
    }

    @Override
    public AddressResponse updateAddress(String email, UUID addressId, CreateAddressRequest req) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        Address adr = addressRepo.findByUserIdAndId(u.getId(), addressId)
                .orElseThrow(() -> notFound("Address", addressId));

        if (req.isDefault()) {
            addressRepo.clearDefaultByUserId(u.getId());
            adr.setIsDefault(true);
        }

        if (req.getLabel() != null)        adr.setLabel(req.getLabel());
        if (req.getReceiverName() != null) adr.setReceiverName(req.getReceiverName());
        if (req.getPhone() != null)        adr.setPhone(req.getPhone());
        if (req.getCountryCode() != null)  adr.setCountryCode(req.getCountryCode());
        if (req.getProvince() != null)     adr.setProvince(req.getProvince());
        if (req.getDistrict() != null)     adr.setDistrict(req.getDistrict());
        if (req.getWard() != null)         adr.setWard(req.getWard());
        if (req.getLine1() != null)        adr.setLine1(req.getLine1());
        if (req.getLine2() != null)        adr.setLine2(req.getLine2());
        if (req.getPostalCode() != null)   adr.setPostalCode(req.getPostalCode());

        Address saved = addressRepo.save(adr);
        return toDto(saved);
    }

    @Override
    public void setDefaultAddress(String email, UUID addressId) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        Address adr = addressRepo.findByUserIdAndId(u.getId(), addressId)
                .orElseThrow(() -> notFound("Address", addressId));
        addressRepo.clearDefaultByUserId(u.getId());
        adr.setIsDefault(true);
        addressRepo.save(adr);
    }

    @Override
    public void deleteAddress(String email, UUID addressId) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        Address adr = addressRepo.findByUserIdAndId(u.getId(), addressId)
                .orElseThrow(() -> notFound("Address", addressId));
        addressRepo.delete(adr);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> listAddresses(String email) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        return addressRepo.findAllByUserIdOrderByIsDefaultDescUpdatedAtDesc(u.getId())
                .stream().map(this::toDto).toList();
    }

    // ================= Favorites =================

    @Override
    public void addFavorite(String email, UUID productId, String collectionName) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        if (favoriteRepo.existsByUserIdAndProductId(u.getId(), productId)) {
            favoriteRepo.updateCollectionIfChanged(
                    u.getId(), productId, nvl(collectionName, "default")
            );
            return;
        }
        Favorite f = new Favorite();
        f.setUser(u);
        f.setProduct(f.getProduct());
        f.setCollectionName(nvl(collectionName, "default"));
        favoriteRepo.save(f);
    }

    @Override
    public void removeFavorite(String email, UUID productId) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        favoriteRepo.deleteByUserIdAndProductId(u.getId(), productId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> listFavoriteProductIds(String email) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        return favoriteRepo.findProductIdsByUserId(u.getId());
    }

    // ================= Follow shop =================

    @Override
    public void followShop(String email, UUID shopId) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        if (shopFollowRepo.existsByUserIdAndShopId(u.getId(), shopId)) return;
        ShopFollow sf = new ShopFollow();
        sf.setUser(u);
        sf.setShop(sf.getShop());
        shopFollowRepo.save(sf);
    }

    @Override
    public void unfollowShop(String email, UUID shopId) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        shopFollowRepo.deleteByUserIdAndShopId(u.getId(), shopId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFollowing(String email, UUID shopId) {
        User u = userRepo.findByEmail(email).orElseThrow(() -> notFound("User", email));
        return shopFollowRepo.existsByUserIdAndShopId(u.getId(), shopId);
    }

    // ================= Helpers =================

    private static RuntimeException notFound(String what, Object id) {
        return new IllegalArgumentException(what + " not found: " + Objects.toString(id));
    }

    private static String nvl(String v, String def) {
        return (v == null || v.isBlank()) ? def : v;
    }

    private AddressResponse toDto(Address a) {
        return AddressResponse.builder()
                .id(a.getId())
                .label(a.getLabel())
                .receiverName(a.getReceiverName())
                .phone(a.getPhone())
                .countryCode(a.getCountryCode())
                .province(a.getProvince())
                .district(a.getDistrict())
                .ward(a.getWard())
                .line1(a.getLine1())
                .line2(a.getLine2())
                .postalCode(a.getPostalCode())
                .isDefault(Boolean.TRUE.equals(a.getIsDefault()))
                .build();
    }
}
