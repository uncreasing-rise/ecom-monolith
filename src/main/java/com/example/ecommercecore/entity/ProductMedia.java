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
@Table(name = "product_media", schema = "public", indexes = {
        @Index(name = "idx_media_product", columnList = "product_id, position")
})
public class ProductMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull
    @Column(name = "url", nullable = false, length = Integer.MAX_VALUE)
    private String url;

    @NotNull
    @ColumnDefault("'IMAGE'")
    @Column(name = "media_type", nullable = false, length = Integer.MAX_VALUE)
    private String mediaType;

    @Column(name = "alt", length = Integer.MAX_VALUE)
    private String alt;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "\"position\"", nullable = false)
    private Integer position;

}