package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "flash_sale_items", schema = "public")
public class FlashSaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "flash_sale_id", nullable = false)
    private FlashSale flashSale;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @NotNull
    @Column(name = "original_price", nullable = false)
    private Long originalPrice;

    @NotNull
    @Column(name = "sale_price", nullable = false)
    private Long salePrice;

    @NotNull
    @Column(name = "stock_limit", nullable = false)
    private Integer stockLimit;

    @ColumnDefault("0")
    @Column(name = "sold_count")
    private Integer soldCount;

    @ColumnDefault("1")
    @Column(name = "max_per_user")
    private Integer maxPerUser;

    @ColumnDefault("0")
    @Column(name = "display_order")
    private Integer displayOrder;

}