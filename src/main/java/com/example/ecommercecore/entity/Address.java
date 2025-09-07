package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "addresses", schema = "public", indexes = {
        @Index(name = "idx_addresses_user", columnList = "user_id")
})
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "label", length = Integer.MAX_VALUE)
    private String label;

    @NotNull
    @Column(name = "receiver_name", nullable = false, length = Integer.MAX_VALUE)
    private String receiverName;

    @NotNull
    @Column(name = "phone", nullable = false, length = Integer.MAX_VALUE)
    private String phone;

    @NotNull
    @ColumnDefault("'VN'")
    @Column(name = "country_code", nullable = false, length = Integer.MAX_VALUE)
    private String countryCode;

    @NotNull
    @Column(name = "province", nullable = false, length = Integer.MAX_VALUE)
    private String province;

    @NotNull
    @Column(name = "district", nullable = false, length = Integer.MAX_VALUE)
    private String district;

    @Column(name = "ward", length = Integer.MAX_VALUE)
    private String ward;

    @NotNull
    @Column(name = "line1", nullable = false, length = Integer.MAX_VALUE)
    private String line1;

    @Column(name = "line2", length = Integer.MAX_VALUE)
    private String line2;

    @Column(name = "postal_code", length = Integer.MAX_VALUE)
    private String postalCode;

    @NotNull
    @ColumnDefault("false")
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

}