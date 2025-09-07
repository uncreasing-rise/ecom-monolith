package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "membership_tiers", schema = "public", uniqueConstraints = {
        @UniqueConstraint(name = "membership_tiers_name_key", columnNames = {"name"})
})
public class MembershipTier {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "min_spending", nullable = false)
    private Long minSpending;

    @NotNull
    @ColumnDefault("'{}'")
    @Column(name = "benefits_json", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> benefitsJson;

    @ColumnDefault("'#666666'")
    @Column(name = "color", length = Integer.MAX_VALUE)
    private String color;

    @Column(name = "icon_url", length = Integer.MAX_VALUE)
    private String iconUrl;

    @ColumnDefault("0")
    @Column(name = "display_order")
    private Integer displayOrder;

}