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
@Table(name = "inventories", schema = "public", indexes = {
        @Index(name = "idx_inventory_variant", columnList = "variant_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "inventories_variant_id_warehouse_id_key", columnNames = {"variant_id", "warehouse_id"})
})
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "on_hand", nullable = false)
    private Integer onHand;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "reserved", nullable = false)
    private Integer reserved;

    @ColumnDefault("0")
    @Column(name = "reorder_point")
    private Integer reorderPoint;

    @Column(name = "max_stock")
    private Integer maxStock;

    @Column(name = "last_restocked_at")
    private OffsetDateTime lastRestockedAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

}