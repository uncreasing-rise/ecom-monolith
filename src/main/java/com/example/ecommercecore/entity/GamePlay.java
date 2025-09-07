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

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "game_plays", schema = "public", indexes = {
        @Index(name = "idx_game_plays_daily_plays", columnList = "user_id, game_id, play_date", unique = true)
})
public class GamePlay {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "game_id", nullable = false)
    private MiniGame game;

    @NotNull
    @ColumnDefault("'{}'")
    @Column(name = "result_json", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> resultJson;

    @ColumnDefault("0")
    @Column(name = "coins_won")
    private Integer coinsWon;

    @NotNull
    @ColumnDefault("CURRENT_DATE")
    @Column(name = "play_date", nullable = false)
    private LocalDate playDate;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

}