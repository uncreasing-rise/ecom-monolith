// src/main/java/com/example/ecommercecore/service/impl/CustomUserDetailsServiceImpl.java
package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.entity.UserRole;
import com.example.ecommercecore.repository.UserRepository;
import com.example.ecommercecore.repository.UserRoleRepository;
import com.example.ecommercecore.service.CustomUserDetailsService;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Primary
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public CustomUserDetailsServiceImpl(UserRepository userRepository,
                                        UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Lấy roles của user (JOIN sang role)
        List<UserRole> urs = userRoleRepository.findAllByUserIdFetchRole(u.getId());

        Set<GrantedAuthority> authorities = new HashSet<>();
        urs.forEach(ur -> {
            String code = ur.getRole().getCode(); // ví dụ: ADMIN, SELLER, CUSTOMER
            authorities.add(new SimpleGrantedAuthority("ROLE_" + code.toUpperCase()));
        });

        boolean locked = "BLOCKED".equalsIgnoreCase(String.valueOf(u.getStatus()));
        boolean disabled = "DELETED".equalsIgnoreCase(String.valueOf(u.getStatus()));

        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPasswordHash() == null ? "" : u.getPasswordHash())
                .authorities(authorities)
                .accountLocked(locked)
                .disabled(disabled)
                .build();
    }
}
