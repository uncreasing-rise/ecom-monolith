package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "mini_games", schema = "public", uniqueConstraints = {
        @UniqueConstraint(name = "mini_games_name_key", columnNames = {"name"})
})
public class MiniGame {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "type", nullable = false, length = Integer.MAX_VALUE)
    private String type;

    @NotNull
    @ColumnDefault("'{}'")
    @Column(name = "config_json", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> configJson;

    @ColumnDefault("3")
    @Column(name = "max_plays_per_day")
    private Integer maxPlaysPerDay;

    @NotNull
    @ColumnDefault("'[]'")
    @Column(name = "coin_rewards_json", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> coinRewardsJson;

    @ColumnDefault("true")
    @Column(name = "active")
    private Boolean active;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

}