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
@Table(name = "categories", schema = "public", indexes = {
        @Index(name = "ux_categories_slug_live", columnList = "slug", unique = true),
        @Index(name = "idx_categories_parent", columnList = "parent_id"),
        @Index(name = "idx_categories_path", columnList = "path")
})
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "slug", nullable = false, length = Integer.MAX_VALUE)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "\"position\"", nullable = false)
    private Integer position;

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

/*
 TODO [Reverse Engineering] create field to map the 'path' column
 Available actions: Define target Java type | Uncomment as is | Remove column mapping
    @Column(name = "path", columnDefinition = "ltree")
    private Object path;
*/
}