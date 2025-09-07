package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "product_tags", schema = "public", uniqueConstraints = {
        @UniqueConstraint(name = "product_tags_name_key", columnNames = {"name"})
})
public class ProductTag {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @ColumnDefault("'#666666'")
    @Column(name = "color", length = Integer.MAX_VALUE)
    private String color;

    @ColumnDefault("'NORMAL'")
    @Column(name = "type", length = Integer.MAX_VALUE)
    private String type;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

}