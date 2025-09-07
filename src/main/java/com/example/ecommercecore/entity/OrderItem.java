package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "order_items", schema = "public", indexes = {
        @Index(name = "idx_order_items_order", columnList = "order_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "order_items_order_id_sku_key", columnNames = {"order_id", "sku"})
})
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    @NotNull
    @Column(name = "sku", nullable = false, length = Integer.MAX_VALUE)
    private String sku;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "qty", nullable = false)
    private Integer qty;

    @NotNull
    @Column(name = "unit_price", nullable = false)
    private Long unitPrice;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "discount", nullable = false)
    private Long discount;

    @Column(name = "product_snapshot")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> productSnapshot;

}